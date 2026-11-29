"""One clearly labelled sample copy per approved Hue title; local MySQL only.
Preview by default. --apply backs up first. Existing copies are never changed.
"""
import argparse, csv, datetime, json, subprocess
from pathlib import Path
parser=argparse.ArgumentParser()
parser.add_argument('--apply',action='store_true')
args=parser.parse_args()
root=Path(__file__).resolve().parents[1]
bindir=Path('C:/Program Files/MySQL/MySQL Server 8.0/bin')
connection=['--no-defaults','--host=127.0.0.1','--port=3307','--user=root']
def query(sql):
    r=subprocess.run([str(bindir/'mysql.exe'),*connection,'--default-character-set=utf8mb4','--batch','--raw','--skip-column-names','library'],input=sql,encoding='utf8',capture_output=True)
    if r.returncode:raise RuntimeError(r.stderr)
    return r.stdout.strip()
def text(value):return "CONVERT(X'"+value.encode('utf8').hex()+"' USING utf8mb4)"
assert Path(query('SELECT @@datadir;')).resolve()==(root/'.local/mysql').resolve(),'Unexpected database instance'
rows=list(csv.DictReader((root/'docs/du_lieu_hue_da_lam_sach/danh_muc_chuan_bi_nhap.csv').open(encoding='utf-8-sig')))
assert len(rows)==146 and len({r['source_id'] for r in rows})==146
books={r['isbn']:r for r in [json.loads(line) for line in query("SELECT JSON_OBJECT('id',id,'isbn',isbn,'deleted',is_deleted+0) FROM books;").splitlines()]}
items=[json.loads(line) for line in query("SELECT JSON_OBJECT('id',id,'book_id',book_id,'barcode',barcode) FROM book_items;").splitlines()]
bybarcode={i['barcode']:i for i in items};occupied={i['book_id'] for i in items}
plan=[]
for row in rows:
    book=books[row['isbn']];assert not book['deleted']
    barcode='HUE-LOCAL-'+row['source_id']+'-001'
    if barcode in bybarcode:assert bybarcode[barcode]['book_id']==book['id'],'Barcode belongs to another book'
    plan.append({'source_id':row['source_id'],'book_id':book['id'],'isbn':row['isbn'],'title':row['title'],'barcode':barcode,'location':'Khu thu nghiem local - Hue','action':'KEEP_EXISTING' if book['id'] in occupied else 'CREATE_SAMPLE'})
create=[p for p in plan if p['action']=='CREATE_SAMPLE']
print(json.dumps({'titles':len(plan),'create_sample':len(create),'keep_existing':len(plan)-len(create)}),flush=True)
if not args.apply:raise SystemExit()
stamp=datetime.datetime.now(datetime.timezone.utc).strftime('%Y%m%dT%H%M%SZ')
backup=root/'.local'/('hue-item-seed-'+stamp);backup.mkdir()
r=subprocess.run([str(bindir/'mysqldump.exe'),*connection,'--single-transaction','--skip-lock-tables','--hex-blob','--set-gtid-purged=OFF','--result-file='+str(backup/'library-before.sql'),'library'],capture_output=True)
if r.returncode:raise RuntimeError('Backup failed; no changes applied')
protected=['books','users','borrow_receipts','borrow_details','violation_records','payment_records']
before={t:query('SELECT * FROM '+t+' ORDER BY id;') for t in protected}
old_ids=','.join(str(i['id']) for i in items)
old_items=query('SELECT * FROM book_items WHERE id IN ('+old_ids+') ORDER BY id;') if old_ids else ''
sql=['START TRANSACTION;']
for p in create:
    sql.append('SELECT id FROM books WHERE id='+str(p['book_id'])+' FOR UPDATE;')
    sql.append('INSERT INTO book_items(book_id,barcode,location,item_condition,status) SELECT '+str(p['book_id'])+','+text(p['barcode'])+','+text(p['location'])+",'GOOD','AVAILABLE' WHERE NOT EXISTS (SELECT 1 FROM book_items WHERE book_id="+str(p['book_id'])+');')
sql.append('COMMIT;');query('\n'.join(sql))
assert all(query('SELECT * FROM '+t+' ORDER BY id;')==before[t] for t in protected),'Other data changed; inspect backup'
assert not old_ids or query('SELECT * FROM book_items WHERE id IN ('+old_ids+') ORDER BY id;')==old_items
for p in plan:
    assert int(query('SELECT COUNT(*) FROM book_items WHERE book_id='+str(p['book_id'])+';'))>0
for p in create:
    assert query('SELECT CONCAT(item_condition,\':\',status) FROM book_items WHERE barcode='+text(p['barcode'])+';')=='GOOD:AVAILABLE'
(backup/'plan.json').write_text(json.dumps(plan,ensure_ascii=False,indent=2),encoding='utf8')
result={'date':'2026-10-19','sample_copies_created':len(create),'titles_with_copies':len(plan),'preserved_existing_items':len(items),'existing_books_accounts_transactions_unchanged':True,'backup_directory':backup.name,'sample_location':'Khu thu nghiem local - Hue','not_physical_inventory':True}
(root/'docs/du_lieu_hue_da_lam_sach/KET_QUA_THEM_CUON_LOCAL.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
print(json.dumps(result))
