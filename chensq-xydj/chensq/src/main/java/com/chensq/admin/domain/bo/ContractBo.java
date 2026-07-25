package com.chensq.admin.domain.bo;

import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.co.FileList;
import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;
import java.util.List;


/**
 * 合同管理业务对象 tyc_contract
 *
 * @author zzx
 * @date 2023-05-18
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class ContractBo extends BaseEntity {

    /**
     * 合同id
     */
    @NotNull(message = "合同id不能为空", groups = { EditGroup.class })
    private Long contractId;

    /**
     * 合同名称
     */
    @NotBlank(message = "合同名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String contractName;

    /**
     * 合同类型
     */
    private List<FileList> file;

    /**
     * 排序
     */
    @NotNull(message = "排序不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long sort;

    /**
     * 状态
     */
    private String status;


}
