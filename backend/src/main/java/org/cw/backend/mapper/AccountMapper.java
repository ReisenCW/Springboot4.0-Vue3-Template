package org.cw.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.cw.backend.entity.Account;

@Mapper
public interface AccountMapper {
    @Select("SELECT * FROM account WHERE username = #{text} or email = #{text}")
    Account findAccountByNameOrEmail(String text);
}
