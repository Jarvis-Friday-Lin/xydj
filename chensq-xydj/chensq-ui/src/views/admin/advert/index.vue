<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <!-- <el-form-item label="广告key" prop="keyStr">
        <el-input
          v-model="queryParams.keyStr"
          placeholder="请输入广告key"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item> -->
      <el-form-item label="广告名称" prop="imgName">
        <el-input v-model="queryParams.imgName" placeholder="请输入广告名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option v-for="dict in dict.type.sys_yes_no" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <!-- <el-form-item label="排序" prop="sort">
        <el-input v-model="queryParams.sort" placeholder="请输入排序" clearable @keyup.enter.native="handleQuery" />
      </el-form-item> -->
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['admin:advert:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
          v-hasPermi="['admin:advert:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['admin:advert:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['admin:advert:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="advertList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="广告id" align="center" prop="id" v-if="false" />
      <el-table-column label="广告名称" align="center" prop="imgName" />
      <el-table-column label="图片" align="center" prop="imgUrl" width="100">
        <template slot-scope="scope">
          <image-preview :src="`${baseUrl}${scope.row.imgUrl}`" :width="50" :height="50" />
        </template>
      </el-table-column>
      <!-- <el-table-column label="链接地址" align="center" prop="link" /> -->
      <el-table-column label="显示" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.sys_yes_no" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="sort" />
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['admin:advert:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['admin:advert:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改广告对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="广告位置" prop="keyStr">
          <!-- <el-input v-model="form.keyStr" placeholder="请输入广告key" /> -->
          <el-select v-model="form.keyStr" filterable>
            <el-option v-for="dict in dict.type.advert_location_key" :key="dict.value" :label="dict.label"
              :value="dict.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="广告名称" prop="imgName">
          <el-input v-model="form.imgName" placeholder="请输入广告名称" />
        </el-form-item>
        <el-form-item label="图片" prop="imgUrl">
          <image-upload v-model="form.imgUrl" @input="imgCall" :limit="1" :fileSize="20" />
        </el-form-item>
        <el-form-item label="广告跳转页面" prop="link">
          <el-cascader v-model="linkArr" :options="options" :props="props" clearable
            @change="handleChange"></el-cascader>
        </el-form-item>
        <el-form-item label="显示" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio v-for="dict in dict.type.sys_yes_no" :key="dict.value" :label="dict.value">{{ dict.label
            }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input v-model="form.sort" placeholder="请输入排序" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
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
import { listAdvert, getAdvert, delAdvert, addAdvert, updateAdvert } from "@/api/admin/advert";
import {
  listTycCategory
} from "@/api/admin/tycCategory";
import {
  listStore,
} from "@/api/admin/store";
import ImageUpload from "@/components/ImageUpload"

export default {
  name: "Advert",
  dicts: ['sys_yes_no', 'advert_location_key'],
  components: {
    ImageUpload,
  },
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
      // 广告表格数据
      advertList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        keyStr: undefined,
        imgName: undefined,
        imgUrl: undefined,
        status: undefined,
        sort: undefined,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        keyStr: [
          { required: true, message: "广告位置不能为空", trigger: "blur" }
        ],
        imgUrl: [
          { required: true, message: "图片不能为空", trigger: "blur" }
        ],
      },
      baseUrl: process.env.VUE_APP_BASE_API,
      linkArr:[],
      props: {
        checkStrictly: true,
        lazy: true,
        lazyLoad: this.getData,
      },
      options: [{
        value: '/pages/mall/mall',
        label: '商城',
        children: [
        {
          value: '/pageMy/pub/pub',
          label: '酒馆',
        }, {
          value: '/pageMy/pub/pub?categoryId=19',
          label: '烧烤',
        }]
      }, {
        value: '/pages/my/myInfo',
        label: '个人',
        children: [{
          value: '/pageMy/address/address',
          label: '地址',
        }]
      },
      ],
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询广告列表 */
    getList() {
      this.loading = true;
      listAdvert(this.queryParams).then(response => {
        this.advertList = response.rows;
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
        keyStr: undefined,
        imgName: undefined,
        imgUrl: undefined,
        link: undefined,
        status: 'Y',
        sort: undefined,
        remark: undefined,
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
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加广告";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.linkArr = row.link? row.link.split(",") : [];
      this.loading = true;
      this.reset();
      const id = row.id || this.ids
      getAdvert(id).then(response => {
        this.loading = false;
        this.form = response.data;
        this.open = true;
        this.title = "修改广告";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.buttonLoading = true;
          this.form.link = this.linkArr.join(",")
          if (this.form.id != null) {
            updateAdvert(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          } else {
            addAdvert(this.form).then(response => {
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
      this.$modal.confirm('是否确认删除广告编号为"' + ids + '"的数据项？').then(() => {
        this.loading = true;
        return delAdvert(ids);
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
      this.download('admin/advert/export', {
        ...this.queryParams
      }, `advert_${new Date().getTime()}.xlsx`)
    },
    imgCall(val) {
      console.log("图片操作",val);
      let urlList = "";
      for (let i in val) {
        urlList+= val[i].url.replace("/xydj-admin", "");
        if(i < val.length-1){
          urlList+= ","
        }
      }
      this.form.imgUrl = urlList
    },
    lazyLoad(node, resolve) {
      console.log("node", node);
      this.getData(node, resolve);
    },
    async getData(node, resolve) {
      let that = this;
      let level = node.level;
      console.log("node", node);
      if (node.data) {
        resolve();
      }
      if (node.label == '商城') {
        let params = {
          keyStr: 'store',
          //xhr.status:获取当前服务器的响应状态  200=>成功
          status: '0'
        }
        let res1 = await listTycCategory(params);
        console.log("分类列表", res1);
        let nodes = res1.rows.map(item => ({
          value: `/pages/mall/mall?cId=${item.id}`,
          label: `${item.valueStr}`
        }))
        resolve(nodes);
      }
      if (node.parent.label == '商城') {
        let params = {
          categoryId: '17',
          status: '0'
        }
        switch (node.label) {
          case '酒馆':
            params.categoryId = '17'
            break;
          case '烧烤':
            params.categoryId = '19'
            break;
          default:
          params.categoryId = node.data.value.replace("/pages/mall/mall?cId=","")
            break;
        }
        let res2 = await listStore(params);
        let nodes = res2.rows.map(item => ({
          value: `/pages/mall/goods?storeId=${item.id}`,
          label: `${item.storeName}`,
          leaf: true
        }))
        resolve(nodes);
      }

    },
    handleChange(val) {
      console.log("val", val);
    }
  }
};
</script>
