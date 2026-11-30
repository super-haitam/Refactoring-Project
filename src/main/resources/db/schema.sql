-- Coffee shop database schema.
-- Reconstructed from the SQL in the original app (it shipped no schema file),
-- so column types are best guesses and will be tightened during the data-layer refactor.

CREATE DATABASE IF NOT EXISTS coffeeshop;
USE coffeeshop;

CREATE TABLE IF NOT EXISTS adminlogininfo (
    username VARCHAR(50)  PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(100),
    phone    VARCHAR(20),
    password VARCHAR(100) NOT NULL,
    pin      VARCHAR(10)  NOT NULL
);

CREATE TABLE IF NOT EXISTS employeelogininfo (
    username VARCHAR(50)  PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(100),
    phone    VARCHAR(20),
    password VARCHAR(100) NOT NULL,
    pin      VARCHAR(10)  NOT NULL
);

CREATE TABLE IF NOT EXISTS allemployeeinfo (
    ID          VARCHAR(20)  PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(100),
    phone       VARCHAR(20),
    address     VARCHAR(255),
    catagory    VARCHAR(50),
    bloodgroup  VARCHAR(5),
    JoiningDate VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS allfoodmenu (
    productID    VARCHAR(20)  PRIMARY KEY,
    productName  VARCHAR(100) NOT NULL,
    productPrice INT          NOT NULL,
    ProductType  VARCHAR(50),
    ProductImage LONGBLOB
);

-- Cart of the order in progress. The refactor moves this into memory (domain.Cart),
-- after which this table can be dropped.
CREATE TABLE IF NOT EXISTS orderinfo (
    ID       VARCHAR(20)  PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    quantity INT          NOT NULL,
    price    INT          NOT NULL
);

CREATE TABLE IF NOT EXISTS salesinfo (
    orderNo     VARCHAR(20) PRIMARY KEY,
    date        VARCHAR(20) NOT NULL,
    orderAmount INT         NOT NULL
);
