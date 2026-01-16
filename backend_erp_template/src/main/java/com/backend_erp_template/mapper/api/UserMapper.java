package com.backend_erp_template.mapper.api;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.backend_erp_template.pojo.entity.User;
import com.backend_erp_template.pojo.entity.UserLoginLog;

@Mapper
public interface UserMapper {

    @Insert("""
            INSERT INTO users
              (uuid, nick_name, username, password, avatar_url, permission, created_at, updated_at, last_login_at, last_login_source)
            VALUES
              (#{uuid}, #{nickName}, #{username}, #{password}, #{avatarUrl}, #{permission}, #{createdAt}, #{updatedAt}, #{lastLoginAt}, #{lastLoginSource})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("""
            SELECT COUNT(1)
            FROM users
            WHERE username = #{username}
            """)
    int countByUsername(String username);

    @Select("""
            SELECT
              id,
              uuid,
              nick_name AS nickName,
              username,
              password,
              avatar_url AS avatarUrl,
              permission,
              created_at AS createdAt,
              updated_at AS updatedAt,
              last_login_at AS lastLoginAt,
              last_login_source AS lastLoginSource
            FROM users
            WHERE username = #{username}
            """)
    User findByUsername(String username);

    @Select("""
            SELECT
              id,
              uuid,
              nick_name AS nickName,
              username,
              password,
              avatar_url AS avatarUrl,
              permission,
              created_at AS createdAt,
              updated_at AS updatedAt,
              last_login_at AS lastLoginAt,
              last_login_source AS lastLoginSource
            FROM users
            WHERE uuid = #{uuid}
            """)
    User findByUuid(String uuid);

    @Update("""
            UPDATE users
            SET
              last_login_at = #{lastLoginAt},
              last_login_source = #{lastLoginSource},
              updated_at = #{updatedAt}
            WHERE id = #{id}
            """)
    int updateLoginMeta(User user);

    @Update("""
            UPDATE users
            SET
              password = #{password},
              updated_at = #{updatedAt}
            WHERE id = #{id}
            """)
    int updatePassword(User user);

    @Update("""
            <script>
            UPDATE users
            <set>
              <if test="nickName != null">nick_name = #{nickName},</if>
              <if test="username != null">username = #{username},</if>
              <if test="password != null">password = #{password},</if>
              <if test="avatarUrl != null">avatar_url = #{avatarUrl},</if>
              <if test="permission != null">permission = #{permission},</if>
              updated_at = #{updatedAt}
            </set>
            WHERE uuid = #{uuid}
            </script>
            """)
    int updateByUuid(User user);

    @Update("""
            DELETE FROM users
            WHERE uuid = #{uuid}
            """)
    int deleteByUuid(String uuid);

    @Select("""
            <script>
            SELECT
              id,
              uuid,
              nick_name AS nickName,
              username,
              password,
              avatar_url AS avatarUrl,
              permission,
              created_at AS createdAt,
              updated_at AS updatedAt,
              last_login_at AS lastLoginAt,
              last_login_source AS lastLoginSource
            FROM users
            <where>
              <if test="keywordLike != null">
                AND (username ILIKE #{keywordLike} OR nick_name ILIKE #{keywordLike})
              </if>
              <if test="permission != null">
                AND permission = #{permission}
              </if>
              <if test="startAt != null">
                AND created_at &gt;= #{startAt}
              </if>
              <if test="endAt != null">
                AND created_at &lt;= #{endAt}
              </if>
            </where>
            ORDER BY ${sortColumn} ${sortOrder}
            LIMIT #{limit}
            OFFSET #{offset}
            </script>
            """)
    List<User> listUsers(
            @Param("keywordLike") String keywordLike,
            @Param("permission") Integer permission,
            @Param("startAt") java.time.LocalDateTime startAt,
            @Param("endAt") java.time.LocalDateTime endAt,
            @Param("sortColumn") String sortColumn,
            @Param("sortOrder") String sortOrder,
            @Param("offset") int offset,
            @Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(1)
            FROM users
            <where>
              <if test="keywordLike != null">
                AND (username ILIKE #{keywordLike} OR nick_name ILIKE #{keywordLike})
              </if>
              <if test="permission != null">
                AND permission = #{permission}
              </if>
              <if test="startAt != null">
                AND created_at &gt;= #{startAt}
              </if>
              <if test="endAt != null">
                AND created_at &lt;= #{endAt}
              </if>
            </where>
            </script>
            """)
    long countUsers(
            @Param("keywordLike") String keywordLike,
            @Param("permission") Integer permission,
            @Param("startAt") java.time.LocalDateTime startAt,
            @Param("endAt") java.time.LocalDateTime endAt);

    @Insert("""
            INSERT INTO user_login_logs
              (uuid, login_source)
            VALUES
              (#{uuid}, #{loginSource})
            """)
    int insertLoginLog(@Param("uuid") String uuid, @Param("loginSource") String loginSource);

    @Select("""
            <script>
            SELECT
              l.id,
              l.uuid,
              u.nick_name AS nickName,
              u.username AS username,
              u.avatar_url AS avatarUrl,
              l.login_at AS loginAt,
              l.login_source AS loginSource
            FROM user_login_logs l
            LEFT JOIN users u
              ON u.uuid = l.uuid
            <where>
              <if test="uuid != null">
                AND l.uuid = #{uuid}
              </if>
              <if test="loginSource != null">
                AND l.login_source = #{loginSource}
              </if>
              <if test="startAt != null">
                AND l.login_at &gt;= #{startAt}
              </if>
              <if test="endAt != null">
                AND l.login_at &lt;= #{endAt}
              </if>
            </where>
            ORDER BY ${sortColumn} ${sortOrder}
            LIMIT #{limit}
            OFFSET #{offset}
            </script>
            """)
    List<UserLoginLog> listLoginLogs(
            @Param("uuid") String uuid,
            @Param("loginSource") String loginSource,
            @Param("startAt") java.time.LocalDateTime startAt,
            @Param("endAt") java.time.LocalDateTime endAt,
            @Param("sortColumn") String sortColumn,
            @Param("sortOrder") String sortOrder,
            @Param("offset") int offset,
            @Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(1)
            FROM user_login_logs
            <where>
              <if test="uuid != null">
                AND uuid = #{uuid}
              </if>
              <if test="loginSource != null">
                AND login_source = #{loginSource}
              </if>
              <if test="startAt != null">
                AND login_at &gt;= #{startAt}
              </if>
              <if test="endAt != null">
                AND login_at &lt;= #{endAt}
              </if>
            </where>
            </script>
            """)
    long countLoginLogs(
            @Param("uuid") String uuid,
            @Param("loginSource") String loginSource,
            @Param("startAt") java.time.LocalDateTime startAt,
            @Param("endAt") java.time.LocalDateTime endAt);
}
