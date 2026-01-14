-- mysql
DROP TABLE IF EXISTS account;

CREATE TABLE account(
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50),
    email VARCHAR(100),
    password VARCHAR(100)
)

-- 创建一个admin, id = 0, name = admin, password = '$2a$10$UuUprrUn.T4dAsF68FqzOepyUTfA0/wFuBuyAFP7wPOphTuaErgbO' (123456)

CREATE UNIQUE INDEX account_name_index ON account(username);
CREATE UNIQUE INDEX account_email_index ON account(email);