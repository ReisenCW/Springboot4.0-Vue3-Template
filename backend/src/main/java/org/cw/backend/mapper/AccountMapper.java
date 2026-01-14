package org.cw.backend.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.cw.backend.entity.Account;

@Mapper
public interface AccountMapper {
    @Select("SELECT * FROM account WHERE username = #{text} or email = #{text}")
    Account findAccountByNameOrEmail(String text);

    @Insert("INSERT INTO account (username, email, password) VALUES (#{username}, #{email}, #{password})")
    int createAccount(String username, String email, String password);

    @Update("UPDATE account SET password = #{password} WHERE email = #{email}")
    int resetPassword(String email, String password);
}
