package com.mwu.one.module.system.dal.dataobject.dept;


import com.mwu.one.module.system.dal.dataobject.BaseDO;
import jakarta.persistence.*;
import lombok.*;

/**
 * 用户和岗位关联
 *
 * @author ruoyi
 */
@Table(name = "system_user_post")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class UserPostDO extends BaseDO {

    /**
     * 自增主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 用户 ID
     *
     * 关联 {@link AdminUserDO#getId()}
     */
    private Long userId;
    /**
     * 角色 ID
     *
     * 关联 {@link PostDO#getId()}
     */
    private Long postId;

}
