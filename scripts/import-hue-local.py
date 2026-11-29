"""Import the approved Hue catalog into the project's local MySQL only.

Default is preview. --apply backs up the database before one atomic import.
Uses the loopback-only root account configured by start-mysql.ps1.
"""
import argparse
import csv
import datetime
import json
import subprocess
from pathlib import Path

parser = argparse.ArgumentParser()
parser.add_argument('--apply', action='store_true')
args = parser.parse_args()
root = Path(__file__).resolve().parents[1]
bin_dir = Path('C:/Program Files/MySQL/MySQL Server 8.0/bin')
connection = ['--no-defaults', '--host=127.0.0.1', '--port=3307', '--user=root']

def query(sql):
    result = subprocess.run([str(bin_dir/'mysql.exe'), *connection,
                             '--default-character-set=utf8mb4', '--batch',
                             '--skip-column-names', 'library'],
                            input=sql, encoding='utf8', capture_output=True)
    if result.returncode:
        raise RuntimeError(result.stderr)
    return result.stdout.strip()

def literal(value):
    return "CONVERT(X'" + value.encode('utf8').hex() + "' USING utf8mb4)"

actual = Path(query('SELECT @@datadir;')).resolve()
assert actual == (root/'.local/mysql').resolve(), 'Refusing a different MySQL instance'
with (root/'docs/du_lieu_hue_da_lam_sach/danh_muc_chuan_bi_nhap.csv').open(encoding='utf-8-sig', newline='') as stream:
    rows = list(csv.DictReader(stream))
assert len(rows) == 146 and len({r['isbn'] for r in rows}) == 146
existing = {}
for line in query('SELECT isbn, id, HEX(title), is_deleted+0 FROM books;').splitlines():
    isbn, book_id, title, deleted = line.split('\t')
    existing[isbn] = (int(book_id), bytes.fromhex(title).decode('utf8'), deleted)
pending = []
for row in rows:
    number = row['isbn']
    assert len(number) == 13 and number.isdigit()
    assert sum(int(c)*(1 if i%2==0 else 3) for i,c in enumerate(number))%10 == 0
    assert all(0 < len(row[k]) <= 255 for k in ['title','author','category'])
    assert row['full_author'] in row['description']
    if number in existing:
        assert existing[number][1] == row['title'] and existing[number][2] == '0', 'Existing ISBN conflict: '+number
    else:
        pending.append(row)
print(json.dumps({'approved': len(rows), 'already_present': len(rows)-len(pending), 'to_insert': len(pending)}))
if not args.apply:
    raise SystemExit()
stamp = datetime.datetime.now(datetime.timezone.utc).strftime('%Y%m%dT%H%M%SZ')
backup = root/'.local'/('hue-import-'+stamp)
backup.mkdir()
dump = subprocess.run([str(bin_dir/'mysqldump.exe'), *connection,
                       '--single-transaction', '--skip-lock-tables', '--hex-blob',
                       '--set-gtid-purged=OFF', '--result-file='+str(backup/'library-before.sql'),
                       'library'], capture_output=True)
if dump.returncode:
    raise RuntimeError('Backup failed; nothing imported')
before = query('SELECT COUNT(*) FROM books;')
protected = ['book_items','users','borrow_receipts','borrow_details','violation_records','payment_records']
snapshots = {table: query('SELECT * FROM '+table+' ORDER BY id;') for table in protected}
old_ids = ','.join(str(value[0]) for value in existing.values())
old_books = query('SELECT * FROM books WHERE id IN ('+old_ids+') ORDER BY id;') if old_ids else ''
sql = ["SET time_zone='+00:00';", 'START TRANSACTION;']
for row in pending:
    category = literal(row['category'])
    sql.append(f'INSERT INTO categories(name) SELECT {category} WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name={category});')
    fields = ','.join(literal(row[k]) for k in ['title','author','isbn','publisher'])
    sql.append('INSERT INTO books(title,author,isbn,publisher,publication_year,category_id,description,is_deleted,created_at,updated_at) '
               f'SELECT {fields},{int(row["publication_year"])},id,{literal(row["description"])},0,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6) FROM categories WHERE name={category};')
sql.append('COMMIT;')
query('\n'.join(sql))
mapping = []
for row in rows:
    book_id = query('SELECT id FROM books WHERE isbn='+literal(row['isbn'])+' AND is_deleted=0;')
    assert book_id.isdigit(), 'Imported book missing'
    mapping.append({'source_id':row['source_id'], 'book_id':int(book_id), 'isbn':row['isbn']})
assert int(query('SELECT COUNT(*) FROM books;')) == int(before)+len(pending)
assert all(query('SELECT * FROM '+table+' ORDER BY id;') == snapshots[table] for table in protected), 'Existing data changed during import; inspect backup'
assert not old_ids or query('SELECT * FROM books WHERE id IN ('+old_ids+') ORDER BY id;') == old_books
(backup/'source-book-map.json').write_text(json.dumps(mapping,ensure_ascii=False,indent=2),encoding='utf8')
print(json.dumps({'inserted':len(pending), 'verified':len(mapping), 'backup_directory':str(backup), 'book_items_created':0}))
