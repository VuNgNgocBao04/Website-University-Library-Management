"""Prepare catalog CSV with full authors retained; never connect to MySQL."""
import csv
import json
from pathlib import Path

root = Path(__file__).resolve().parents[1]
folder = root / 'docs/du_lieu_hue_da_lam_sach'
with (folder / 'tat_ca_240_da_chuan_hoa.csv').open(encoding='utf-8-sig', newline='') as stream:
    source = list(csv.DictReader(stream))
rows = []
adapted = []
decisions = []
def next_action(record):
    issues = set(record['issues'].split(';'))
    actions = []
    if record['status'] == 'DUPLICATE':
        return 'Không nhập riêng; tham chiếu source_id ' + record['duplicate_of']
    if record['status'] == 'EXCLUDED':
        return 'Không nhập: ngoài phạm vi đầu sách đại học đã tuyển chọn.'
    if 'MISSING_AUTHOR' in issues:
        actions.append('Cần trang tên sách hoặc biểu ghi đúng ấn bản để xác minh tác giả; không chép tác giả từ sách cùng tên.')
    if issues & {'ISBN_METADATA_CONFLICT', 'EDITION_YEAR_REVIEW'}:
        actions.append('Đối chiếu trang bản quyền: ISBN, năm, lần tái bản và số tập. Không nhập các hồ sơ xung đột như đầu sách độc lập.')
    if 'POSSIBLE_DUPLICATE_TITLE' in issues:
        actions.append('So sánh trang tên/bản quyền với các hồ sơ cùng tên; chưa gộp chỉ theo nhan đề.')
    if 'AUTHOR_METADATA_REVIEW' in issues:
        actions.append('Xác minh chủ biên và người tham gia từ trang danh sách biên soạn; giữ danh sách gốc.')
    if issues & {'ISBN_MISSING', 'ISBN_INVALID'}:
        actions.append('Chưa đủ điều kiện API hiện tại: ISBN bắt buộc. Cần ISBN đúng hoặc triển khai ISBN nullable trước; không dùng mã giả.')
    if 'MISSING_PUBLISHER' in issues:
        actions.append('Nhà xuất bản chưa xác minh; để thiếu, không suy từ cơ quan tác giả.')
    if issues & {'ELECTRONIC_ONLY_REVIEW', 'INTERNAL_TEACHING_MATERIAL'}:
        actions.append('Xác minh loại tài liệu và sự tồn tại bản in trước khi tạo cuốn vật lý.')
    return ' '.join(actions)

for record in source:
    long_author_only = record['status'] == 'REVIEW' and record['issues'] == 'TOO_LONG_AUTHOR'
    eligible = record['status'] == 'READY' or long_author_only
    decisions.append(dict(source_id=record['source_id'], title=record['title'],
                          decision='PREPARED' if eligible else record['status'],
                          issues=record['issues'], duplicate_of=record['duplicate_of'],
                          related_source_ids=record['related_source_ids'],
                          action='Có thể ánh xạ vào dữ liệu nhập; giữ mô tả đầy đủ.' if eligible else next_action(record),
                          source_url=record['source_url'], evidence=record['research_sources']))
    if record['status'] != 'READY' and not long_author_only:
        continue
    full_author = record['author']
    author = full_author
    if long_author_only:
        author = full_author.split(',')[0].strip() + ' và các tác giả khác'
        adapted.append(record['source_id'])
    description = 'Danh sách tác giả theo nguồn: ' + full_author
    description += '\nNguồn thư mục: ' + record['source_url']
    description += '\nThông tin được biên mục từ nguồn; cần đối chiếu bản sách thực tế khi tiếp nhận.'
    rows.append(dict(source_id=record['source_id'], title=record['title'], author=author,
                     full_author=full_author, isbn=record['isbn'], publisher=record['publisher'],
                     publication_year=record['publication_year'], category=record['category'],
                     description=description, source_url=record['source_url'],
                     preparation='AUTHOR_DISPLAY_ADAPTED' if long_author_only else 'READY'))

assert len({r['source_id'] for r in rows}) == len(rows)
assert len({r['isbn'] for r in rows}) == len(rows)
for row in rows:
    assert row['title'].strip() and len(row['title']) <= 255
    assert len(row['publisher']) <= 255
    assert row['publication_year'].isdigit() and 1000 <= int(row['publication_year']) <= 2026
    assert row['category'] and row['category'] != 'Chưa phân loại'
    assert 0 < len(row['author']) <= 255
    assert row['full_author'] in row['description']
    number = row['isbn']
    assert len(number) == 13 and number.isdigit() and number.startswith(('978', '979'))
    assert sum(int(c) * (1 if i % 2 == 0 else 3) for i, c in enumerate(number)) % 10 == 0

assert len(decisions) == len(source) == len({r['source_id'] for r in decisions})
assert sum(d['decision'] == 'PREPARED' for d in decisions) == len(rows)
prepared_ids = {r['source_id'] for r in rows}
assert not any(r['source_id'] in prepared_ids for r in source
               if set(r['issues'].split(';')) & {'MISSING_AUTHOR', 'POSSIBLE_DUPLICATE_TITLE',
                   'ISBN_METADATA_CONFLICT', 'EDITION_YEAR_REVIEW', 'AUTHOR_METADATA_REVIEW'})
for name, data in [('quyet_dinh_nhap_240.csv', decisions),
                   ('tam_hoan_nhap.csv', [d for d in decisions if d['decision'] == 'REVIEW'])]:
    with (folder / name).open('w', encoding='utf-8-sig', newline='') as stream:
        writer = csv.DictWriter(stream, fieldnames=list(decisions[0]))
        writer.writeheader()
        writer.writerows(data)

with (folder / 'danh_muc_chuan_bi_nhap.csv').open('w', encoding='utf-8-sig', newline='') as stream:
    writer = csv.DictWriter(stream, fieldnames=list(rows[0]))
    writer.writeheader()
    writer.writerows(rows)
report = f'''# Chuẩn bị dữ liệu nhập ứng dụng

Có **{len(rows)} đầu sách** trong `danh_muc_chuan_bi_nhap.csv`: {len(rows)-len(adapted)} bản READY và {len(adapted)} bản chỉ vướng độ dài tác giả.

Nhóm điều chỉnh cách hiển thị tác giả: {', '.join(adapted)}. Cột `author` hiển thị người đầu tiên theo thứ tự nguồn và “các tác giả khác”; không gán người đó là chủ biên nếu nguồn không ghi. Toàn bộ tên được giữ nguyên trong `full_author` và `description`. Khi nhập, bắt buộc ghi `description` để không mất danh sách tác giả. Dữ liệu rà soát gốc không bị rút ngắn hoặc đổi trạng thái.

File này là dữ liệu chuẩn bị, chưa phải request JSON trực tiếp: cần ánh xạ `category` sang categoryId của database đích. Chưa nhập MySQL, chưa tạo barcode/BookItem và chưa xác nhận thư viện sở hữu bản in. Không dùng ISBN làm barcode.

Các bản thiếu/sai ISBN, thiếu tác giả, xung đột ấn bản hoặc chỉ có bản điện tử vẫn nằm ngoài file này. Không điền ISBN giả hoặc mã nội bộ vào cột ISBN.

## Kiểm soát trước khi nhập database

- `quyet_dinh_nhap_240.csv`: quyết định cho đủ 240 dòng, giữ source_id, liên kết trùng và nguồn bằng chứng.
- `tam_hoan_nhap.csv`: {sum(d['decision']=='REVIEW' for d in decisions)} dòng chưa nhập, kèm việc cần làm cụ thể cho từng dòng. Không coi các lỗi này đã được xác minh xong.
- Bản trùng đã xác nhận không được tạo Book riêng. Khi lưu quan hệ nguồn, trỏ về `duplicate_of`; nếu bản đại diện còn vướng thì cả nhóm vẫn chờ.
- Bản nghi trùng chưa được tự gộp, nhất là khác năm hoặc số tập. Toàn bộ nhóm có xung đột ISBN bị giữ ngoài danh sách nhập.
- Thiếu tác giả không được thay bằng tên ngẫu nhiên hoặc tên trường. Cần chứng cứ đúng sách trước khi đưa vào danh mục sử dụng.
- Khi nhập thật, kiểm tra ISBN đã có ở database đích và lưu ánh xạ source_id → Book.id để chạy lại không nhân bản sách. Không ghi đè sách hoặc giao dịch đang tồn tại chỉ vì tên tương tự.
- Tạo Category trước rồi ánh xạ categoryId; nhập Book trong transaction. BookItem chỉ được tạo theo số cuốn thực tế đã tiếp nhận.

Ứng dụng hiện vẫn yêu cầu ISBN; file này tương thích yêu cầu đó. Chưa thực hiện migration hoặc thay đổi API cho ISBN nullable.

Tạo lại sau mỗi lần cập nhật bộ CSV:

```powershell
python scripts/prepare-hue-import.py
```

Đã kiểm tra tính duy nhất source_id/ISBN, checksum ISBN, giới hạn tên hiển thị và danh sách tác giả đầy đủ trong mô tả.
'''
(folder / 'CHUAN_BI_NHAP.md').write_text(report, encoding='utf8')
print(json.dumps({'prepared': len(rows), 'adapted_author_ids': adapted, 'database_modified': False}))
