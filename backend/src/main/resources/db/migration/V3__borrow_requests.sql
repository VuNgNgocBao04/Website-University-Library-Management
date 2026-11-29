CREATE TABLE borrow_requests (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 reader_id BIGINT NOT NULL,
 book_id BIGINT NOT NULL,
 book_item_id BIGINT NOT NULL,
 resolved_by_id BIGINT,
 status VARCHAR(30) NOT NULL,
 created_at DATETIME(6) NOT NULL,
 updated_at DATETIME(6) NOT NULL,
 expires_at DATETIME(6),
 FOREIGN KEY(reader_id) REFERENCES users(id),
 FOREIGN KEY(book_id) REFERENCES books(id),
 FOREIGN KEY(book_item_id) REFERENCES book_items(id),
 FOREIGN KEY(resolved_by_id) REFERENCES users(id),
 INDEX idx_borrow_requests_reader_status(reader_id,status),
 INDEX idx_borrow_requests_item_status(book_item_id,status),
 INDEX idx_borrow_requests_status_created(status,created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
