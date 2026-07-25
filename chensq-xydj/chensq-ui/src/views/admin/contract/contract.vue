<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="合同名称" prop="contractName">
        <el-input v-model="queryParams.contractName" placeholder="请输入合同名称" clearable
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['admin:contract:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
          v-hasPermi="['admin:contract:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['admin:contract:remove']">删除</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"-->
<!--          v-hasPermi="['admin:contract:export']">导出</el-button>-->
<!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="contractList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="合同id" align="center" prop="contractId" v-if="true" />
      <el-table-column label="合同名称" align="center" prop="contractName" />
      <el-table-column label="合同文件" align="center" prop="file">
        <template slot-scope="scope">
          <el-link v-if="scope.row.file && scope.row.file.length>0" type="primary" :href="baseUrl+scope.row.file[0].url" target="_blank">{{ scope.row.file[0].name }}</el-link>
<!--          <span v-if="scope.row.file && scope.row.file.length>0" @click="handlePreview(scope.row.file[0])">{{ scope.row.file[0].name }}</span>-->
        </template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="sort" />
<!--      <el-table-column label="状态" align="center" prop="status" />-->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['admin:contract:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['admin:contract:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改合同管理对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同名称" prop="contractName">
          <el-input v-model="form.contractName" placeholder="请输入合同名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort"  controls-position="right" :min="0" :max="99999"/>
        </el-form-item>
        <el-form-item label="合同文件" prop="file">
          <file-upload :value="form.file" @input="fileCall" :limit="1" :file-size="100" :fileType="['doc', 'xls', 'ppt', 'txt', 'pdf','docx','xlsx']"></file-upload>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    listContract,
    getContract,
    delContract,
    addContract,
    updateContract
  } from "@/api/admin/contract";

  export default {
    name: "Contract",
    data() {
      return {
        fileList: [],
        baseUrl: process.env.VUE_APP_BASE_API,
        // 按钮loading
        buttonLoading: false,
        // 遮罩层
        loading: true,
        // 选中数组
        ids: [],
        // 非单个禁用
        single: true,
        // 非多个禁用
        multiple: true,
        // 显示搜索条件
        showSearch: true,
        // 总条数
        total: 0,
        // 合同管理表格数据
        contractList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          contractName: undefined,
          status: undefined,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          contractName: [{
            required: true,
            message: "合同名称不能为空",
            trigger: "blur"
          }],
          file: [{
            required: true,
            message: "合同类型不能为空",
            trigger: "change"
          }],
          sort: [{
            required: true,
            message: "排序不能为空",
            trigger: "blur"
          }]
        }
      };
    },
    created() {
      this.getList();
    },
    methods: {
      /** 查询合同管理列表 */
      getList() {
        this.loading = true;
        listContract(this.queryParams).then(response => {
          this.contractList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },
      // 取消按钮
      cancel() {
        this.open = false;
        this.reset();
      },
      // 表单重置
      reset() {
        this.form = {
          contractId: undefined,
          contractName: undefined,
          file: undefined,
          sort: 0,
          status: undefined,
          createTime: undefined,
          createBy: undefined,
          updateTime: undefined,
          updateBy: undefined
        };
        this.resetForm("form");
      },
      /** 搜索按钮操作 */
      handleQuery() {
        this.queryParams.pageNum = 1;
        this.getList();
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.resetForm("queryForm");
        this.handleQuery();
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.contractId)
        this.single = selection.length !== 1
        this.multiple = !selection.length
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset();
        this.open = true;
        this.title = "添加合同管理";
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.loading = true;
        this.reset();
        const contractId = row.contractId || this.ids
        getContract(contractId).then(response => {
          this.loading = false;
          this.form = response.data;
          this.open = true;
          this.title = "修改合同管理";
        });
      },
      /** 提交按钮 */
      submitForm() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            this.buttonLoading = true;
            if (this.form.contractId != null) {
              updateContract(this.form).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              }).finally(() => {
                this.buttonLoading = false;
              });
            } else {
              addContract(this.form).then(response => {
                this.$modal.msgSuccess("新增成功");
                this.open = false;
                this.getList();
              }).finally(() => {
                this.buttonLoading = false;
              });
            }
          }
        });
      },
      /** 删除按钮操作 */
      handleDelete(row) {
        const contractIds = row.contractId || this.ids;
        this.$modal.confirm('是否确认删除合同管理编号为"' + contractIds + '"的数据项？').then(() => {
          this.loading = true;
          return delContract(contractIds);
        }).then(() => {
          this.loading = false;
          this.getList();
          this.$modal.msgSuccess("删除成功");
        }).catch(() => {}).finally(() => {
          this.loading = false;
        });
      },
      /** 导出按钮操作 */
      handleExport() {
        this.download('admin/contract/export', {
          ...this.queryParams
        }, `contract_${new Date().getTime()}.xlsx`)
      },
      //文件上传钩子
      handleChange(file, fileList) {
        this.fileList = fileList.slice(-3);
      },
      fileCall(val) {
        let fielList = [];
        for (let i in val) {
          let obj = {};
          obj.url = val[i].url.replace("/xydj-admin", "");
          obj.name = val[i].name;
          fielList.push(obj);
        }
        this.form.file = fielList;
      },
      //文件预览
      handlePreview(file) {
        if (file) {
          let url = this.baseUrl+file.url
          const addTypeArray = file.name.split(".");
          const addType = addTypeArray[addTypeArray.length - 1];
          console.log(this.baseUrl);
          console.log('url>>>>>>',url);
          if (addType === "pdf") {
            window.open(url, "_blank");
          }
          //".rar, .zip, .doc, .docx, .xls, .txt, .pdf, .jpg,  .png, .jpeg,"
          else if (addType === "doc" || addType === "docx" || addType === "xls") {
            window.open(
              "http://view.officeapps.live.com/op/view.aspx?src=" + url
            );
          } else if (addType === "txt") {
            window.open(url);
          } else if (["png", "jpg", "jpeg"].includes(addType)) {
            window.open(url);
          } else if (addType === "rar" || addType === "zip") {
            this.$message({
              message: "该文件类型暂不支持预览",
              type: "warning",
            });
            return false;
          }
        }
      },
    }
  };

</script>
