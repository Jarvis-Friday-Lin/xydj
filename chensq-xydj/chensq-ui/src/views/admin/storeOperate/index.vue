<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商户id" prop="storeId">
        <el-input v-model="queryParams.storeId" placeholder="请输入商户id" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['admin:storeOperate:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
          v-hasPermi="['admin:storeOperate:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['admin:storeOperate:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['admin:storeOperate:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="storeOperateList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="false" />
      <el-table-column label="分成类型" align="center" prop="matchRule" :formatter="matchRuleFormat" />
      <el-table-column label="分成列表" align="center" prop="percentageList">
        <template slot-scope="scope">
          <el-descriptions :column="1">
            <el-descriptions-item :label="item.name" v-for="item, index in scope.row.percentageList"
              :key="index">{{item.value}}%</el-descriptions-item>
          </el-descriptions>
        </template>
      </el-table-column>
      <el-table-column label="合计" align="center" prop="percentage" >
        <template slot-scope="scope">
          {{ scope.row.percentage }}%
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['admin:storeOperate:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['admin:storeOperate:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改商户运营对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分成类型" prop="matchRule">
          <el-cascader v-model="form.matchRule" :options="options" :props="props" clearable
            @change="handleChange"></el-cascader>

        </el-form-item>
        <el-form-item label="分成列表" prop="percentageList">
          <div v-for="item, index in form.percentageList" :key="index" style="display:flex">
            <el-input v-model="item.name" placeholder="请输入分成描述" />
            <el-input-number v-model="item.value" :precision="2" :step="0.1" controls-position="right" :max="100"
              placeholder="请输入分成比例">
            </el-input-number>
          </div>
          <el-button type="primary" size="mini" plain @click="addPercentage">+</el-button>
        </el-form-item>
        <el-form-item label="总抽成" prop="percentage">
          <el-input v-model="form.percentage" disabled />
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
import { listStoreOperate, getStoreOperate, delStoreOperate, addStoreOperate, updateStoreOperate } from "@/api/admin/storeOperate";
import {
  listTycCategory
} from "@/api/admin/tycCategory";
import {
  listStore,
} from "@/api/admin/store";
export default {
  name: "StoreOperate",
  data() {
    return {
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
      // 商户运营表格数据
      storeOperateList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        storeId: undefined,
        categoryId: undefined,
        matchRule: undefined,
        percentageList: undefined,
        percentage: undefined
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        storeId: [
          { required: true, message: "商户id不能为空", trigger: "blur" }
        ],
        percentageList: [
          { required: true, message: "分成列表不能为空", trigger: "blur" }
        ],
      },
      props: {
        checkStrictly: true,
        lazy: true,
        lazyLoad: this.getData,
      },
      options: [{
        value: 'all',
        label: '全部',
      }
      ]
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询商户运营列表 */
    getList() {
      this.loading = true;
      listStoreOperate(this.queryParams).then(response => {
        this.storeOperateList = response.rows;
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
        id: undefined,
        storeId: undefined,
        categoryId: undefined,
        matchRule: undefined,
        percentageList: [],
        percentage: undefined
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
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加商户运营";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.loading = true;
      this.reset();
      const id = row.id || this.ids
      getStoreOperate(id).then(response => {
        this.loading = false;
        this.form = response.data;
        if (response.data.matchRule) {
          this.form.matchRule = response.data.matchRule.split(",")
          console.log("matchRule", this.form.matchRule);
        }
        this.open = true;
        this.title = "修改商户运营";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.buttonLoading = true;
          this.form.matchRule = this.form.matchRule.join(",");
          this.sumPercentage();
          if (this.form.id != null) {
            updateStoreOperate(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          } else {
            addStoreOperate(this.form).then(response => {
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
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除商户运营编号为"' + ids + '"的数据项？').then(() => {
        this.loading = true;
        return delStoreOperate(ids);
      }).then(() => {
        this.loading = false;
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {
      }).finally(() => {
        this.loading = false;
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('admin/storeOperate/export', {
        ...this.queryParams
      }, `storeOperate_${new Date().getTime()}.xlsx`)
    },
    addPercentage() {
      let eee = {
        name: '',
        value: 0.00,
      }
      this.form.percentageList.push(eee);
      console.log("percentageList", this.form.percentageList);
    },
    async getData(node, resolve) {
      let that = this;
      let level = node.level;
      console.log("level", level);
      if (level == 1) {
        let params = {
          keyStr: 'store',
        }
        let res1 = await listTycCategory(params);
        console.log("分类列表", res1);
        let nodes = res1.rows.map(item => ({
          value: `${item.id}`,
          label: `${item.valueStr}`
        }))
        resolve(nodes);
      }
      if (level == 2) {
        let params = {
          categoryId: node.data.value,
          status: '0'
        }
        let res2 = await listStore(params);
        let nodes = res2.rows.map(item => ({
          value: `${item.id}`,
          label: `${item.storeName}`,
          leaf: true
        }))
        resolve(nodes);
      }
      resolve();
    },
    handleChange(value) {
      console.log("matchRule", value);
    },
    matchRuleFormat(row) {
      if (row.matchRule) {
        let list = row.matchRule.split(",")
        if (list.length == 1) {
          return "全部"
        } else if (list.length == 2) {
          return "指定分类-" + row.category.valueStr
        } else if (list.length == 3) {
          return row.store.storeName
        }
      }
    },
    sumPercentage() {
      this.form.percentage = 0;
      for (let index = 0; index < this.form.percentageList.length; index++) {
        const element = this.form.percentageList[index];
        this.form.percentage += element.value
      }
    }
  }
};
</script>
