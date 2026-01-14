-- mysql
DROP TABLE IF EXISTS account;
DROP TABLE IF EXISTS persistent_logins;

CREATE TABLE account(
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50),
    email VARCHAR(100),
    password VARCHAR(100)
)

INSERT INTO account(id, username, password) VALUES (1, 'admin', '$2a$10$UuUprrUn.T4dAsF68FqzOepyUTfA0/wFuBuyAFP7wPOphTuaErgbO');

CREATE UNIQUE INDEX account_name_index ON account(username);
CREATE UNIQUE INDEX account_email_index ON account(email);


create table persistent_logins (
    username varchar(64) not null,
    series varchar(64) not null primary key,
    token varchar(64) not null,
    last_used timestamp not null
);