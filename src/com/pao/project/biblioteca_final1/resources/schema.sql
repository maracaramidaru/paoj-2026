
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS librarians;
DROP TABLE IF EXISTS categories;

CREATE TABLE categories (
    category_id   INT          NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100) NOT NULL UNIQUE,
    PRIMARY KEY (category_id)
);

CREATE TABLE books (
    book_id          INT          NOT NULL AUTO_INCREMENT,
    title            VARCHAR(255) NOT NULL,
    author           VARCHAR(255) NOT NULL,
    publication_year INT          NOT NULL,
    isbn_code        VARCHAR(20)  NOT NULL UNIQUE,
    category_id      INT,
    available        TINYINT(1)   NOT NULL DEFAULT 1,
    borrow_count     INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (book_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

CREATE TABLE customers (
    customer_id INT          NOT NULL AUTO_INCREMENT,
    full_name   VARCHAR(255) NOT NULL,
    PRIMARY KEY (customer_id)
);

CREATE TABLE librarians (
    librarian_id INT          NOT NULL AUTO_INCREMENT,
    full_name    VARCHAR(255) NOT NULL,
    department   VARCHAR(255) NOT NULL,
    PRIMARY KEY (librarian_id)
);

CREATE TABLE loans (
    loan_id     INT  NOT NULL AUTO_INCREMENT,
    book_id     INT  NOT NULL,
    customer_id INT  NOT NULL,
    borrow_date DATE NOT NULL,
    return_date DATE,
    PRIMARY KEY (loan_id),
    FOREIGN KEY (book_id)     REFERENCES books(book_id),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE reviews (
    review_id   INT          NOT NULL AUTO_INCREMENT,
    book_id     INT          NOT NULL,
    customer_id INT          NOT NULL,
    comment     TEXT,
    rating      INT          NOT NULL,
    review_date DATE         NOT NULL,
    PRIMARY KEY (review_id),
    FOREIGN KEY (book_id)     REFERENCES books(book_id),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);
