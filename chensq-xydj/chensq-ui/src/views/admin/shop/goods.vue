<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="分类" prop="cId">
        <el-select v-model="queryParams.cId" placeholder="请选择" clearable>
          <el-option v-for="item, index in categoryList" :key="index" :label="item.valueStr" :value="item.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="商品名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入商品名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['admin:goods:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
          v-hasPermi="['admin:goods:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['admin:goods:remove']">删除</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="goodsList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="分类" align="center" prop="cid" :formatter="categoryFormat" />
      <el-table-column label="商品名称" align="center" prop="name" />
      <el-table-column label="商品图片" width="80">
        <template slot-scope="scope">
          <image-preview :src="`${baseUrl}${scope.row.goodsImg}`" :width="50" :height="50" />
        </template>
      </el-table-column>
      <el-table-column label="商品概述" align="center" prop="goodsDescription" />
      <el-table-column label="状态" align="center" prop="goodsStatus">
        <template slot-scope="scope">
              <el-switch
                v-model="scope.row.goodsStatus"
                active-value="1"
                inactive-value="0"
                @change="handleStatusChange(scope.row)"
              ></el-switch>
            </template>
      </el-table-column>

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['admin:goods:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['admin:goods:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改商品对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="720px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
          <el-tab-pane label="基本信息" name="first">
            <el-form-item label="商品名称:" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称" />
            </el-form-item>
            <el-form-item label="分类:" prop="cid">
              <el-select v-model="form.cid" filterable>
                <el-option v-for="item in categoryList" :key="item.id" :label="item.valueStr" :value="item.id">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="商品图片:" prop="goodsImg">
              <!-- <el-input v-model="form.goodsImg" placeholder="请输入商品图片" /> -->
              <image-upload :value="form.goodsImg" @input="imgCall" :limit="1" :fileSize="5"></image-upload>

            </el-form-item>

            <el-form-item label="商品概述:" prop="goodsDescription">
              <el-input v-model="form.goodsDescription" placeholder="请输入商品概述" />
            </el-form-item>

            <el-form-item v-model="form.goodsStatus" label="商品状态" prop="goodsStatus">
              <!-- <el-input v-model="form.goodsDescription" placeholder="请输入商品概述" /> -->
              <el-radio v-model="form.goodsStatus" label="1" selected>上架</el-radio>
              <el-radio v-model="form.goodsStatus" label="0">下架</el-radio>
            </el-form-item>

            <el-form-item label="商品排序:" prop="sort">
              <el-input-number v-model="form.sort" :min="0" controls-position="right" />
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="规格/库存" name="second">
            <el-form-item v-model="form.isProduct" label="规格类型:" prop="isProduct">
              <!-- <el-input v-model="form.goodsDescription" placeholder="请输入商品概述" /> -->
              <el-radio-group v-model="form.isProduct">
                <el-radio label="0">单规格</el-radio>
                <el-radio label="1">多规格</el-radio>
              </el-radio-group>

            </el-form-item>
            <div v-if="form.isProduct == 0">
              <!-- <MultiSpec ref="MultiSpec" /> -->
              <el-form-item label="商品价格:" prop="priceFalse">
                <el-input-number v-model="form.priceFalse" :precision="2" :step="1" :min="0.00"
                  controls-position="right" />
              </el-form-item>

              <el-form-item label="库存数量:" prop="stockTotal">
                <el-input-number v-model="form.stockTotal" :min="0" controls-position="right" />
              </el-form-item>
            </div>
            <div v-if="form.isProduct == 1">
              <!-- <MultiSpec ref="MultiSpec" /> -->
              <el-form-item label="商品规格:" prop="skuAndSpec" v-if="form.skuAndSpec">
                <span>最多添加三个商品规格组，生成的sku数量不能超过50个</span>
                <div v-for="(item, index) in form.skuAndSpec.specs" :key="index">
                  <el-row type="flex" justify="space-between" class="spec-group-item">
                    <el-col :span="8">
                      <el-input v-model="item.specName" @change="skuUpdate" placeholder="请输入规格组名称" />
                    </el-col>

                    <el-col :span="10">
                      <el-row type="flex" justify="space-between">
                        <el-col style="text-align: right;" :span="12">
                          <el-button type="primary" plain size="small" @click="handleAddSpecValue(index)">新增规格值
                          </el-button>
                        </el-col>
                        <el-col style="text-align: right;" :span="12">
                          <el-button type="danger" plain size="small" @click="handleDeleteSpecGroup(index)">删除规格组
                          </el-button>
                        </el-col>
                      </el-row>
                    </el-col>
                  </el-row>
                  <el-row type="flex" justify="space-between" class="spec-value-item"
                    v-for="subItem, subIndex in item.specValues" :key="subIndex">
                    <el-col :span="6" :push="2">
                      <el-input v-model="subItem.specValue" @change="skuUpdate" placeholder="请输入规格值" />
                    </el-col>
                    <el-col style="text-align: right;" :span="4">
                      <el-button type="danger" plain size="small" @click="handleDeleteSpecValue(index, subIndex)">删除规格值
                      </el-button>
                    </el-col>
                  </el-row>
                </div>
                <el-button @click="handleAddSpecGroup()">+ 添加规格组</el-button>
              </el-form-item>
              <el-form-item label="SKU列表:" prop="goodsSkus"
                v-if="form.skuAndSpec && form.skuAndSpec.goodsSkus && form.skuAndSpec.goodsSkus.length > 1">
                <el-row type="flex" justify="">
                  <el-col style="text-align: center;" :span="3">
                    批量设置
                  </el-col>
                  <el-col style="text-align: center;" :span="8">
                    <el-input-number style="width: 140px" v-model="batch.goodsPrice" placeholder="商品价格" :precision="2"
                      :step="1" :min="0.00" controls-position="right" />
                  </el-col>
                  <el-col style="text-align: center;" :span="8">
                    <el-input-number style="width: 140px" v-model="batch.stockNum" placeholder="库存数量" :step="1" :min="0"
                      controls-position="right" />
                  </el-col>
                  <el-col style="text-align: center;" :span="5">
                    <el-button type="info" plain size="small" @click="handleBatchSet">立即设置</el-button>
                  </el-col>
                </el-row>
                <el-table :data="form.skuAndSpec.goodsSkus" :span-method="objectSpanMethod"
                  style="width: 100%; margin-top: 20px">
                  <el-table-column align="center" v-for="item, index in form.skuAndSpec.specs" :key="index"
                    :label="item.specName" v-if="item.specName && item.specName.length > 0" width="100px">
                    <template slot-scope="scope">
                      {{ scope.row.goodsProps[index].specValue || "" }}
                    </template>
                  </el-table-column>

                  <!-- <el-table-column align="center" prop="imageId" label="图片" width="120px">
                  </el-table-column> -->
                  <el-table-column align="center" prop="goodsPriceFalse" label="商品价格" width="130px">
                    <template slot-scope="scope">
                      <el-input-number style="width: 120px" v-model="scope.row.goodsPriceFalse" placeholder="请输入价格"
                        :precision="2" :step="1" :min="0.00" controls-position="right" />
                    </template>
                  </el-table-column>
                  <el-table-column align="center" prop="stockNum" label="库存数量" width="130px">
                    <template slot-scope="scope">
                      <el-input-number style="width: 120px" v-model="scope.row.stockNum" placeholder="请输入库存数量" :step="1"
                        :min="0" controls-position="right" />
                    </template>
                  </el-table-column>
                </el-table>
              </el-form-item>
            </div>
          </el-tab-pane>
          <el-tab-pane label="商品详情" name="third">
            <editor v-model="form.content" :height="400" :minHeight="200"></editor>
          </el-tab-pane>
        </el-tabs>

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
    listGoods,
    getGoods,
    delGoods,
    addGoods,
    updateGoods,
    changeGoodsStatus
  } from "@/api/admin/goods";

  import {
    listTycCategory
  } from "@/api/admin/tycCategory";

  import ImageUpload from "@/components/ImageUpload"
  import Editor from "@/components/Editor/index.vue"
  export default {
    name: "Goods",
    components: {
      Editor,
      ImageUpload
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
        // 商品表格数据
        goodsList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          cId: undefined,
          sId: undefined,
          name: undefined,
          goodsImg: undefined,
          goodsDescription: undefined,
          product: undefined,
          unit: undefined,
          goodsStatus: undefined,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          name: [{
            required: true,
            message: "名称不能为空",
            trigger: "blur"
          }],
          cid: [{
            required: true,
            message: "分类不能为空",
            trigger: "blur"
          }]
        },
        categoryList: [],
        storeId: this.$route.query.id,
        activeName: "first",
        batch: {},
        baseUrl: process.env.VUE_APP_BASE_API,
      };
    },
    created() {
      console.log("id", this.$route.query.id);
      this.queryParams.sId = this.storeId;
      this.getList();
      this.getCategoryList();
    },
    methods: {
      // submitForm(formName) {
      //   this.$refs[formName].validate((valid) => {
      //     if (valid) {
      //       alert('submit!');
      //     } else {
      //       console.log('error submit!!');
      //       return false;
      //     }
      //   });
      // },

      /** 查询商品列表 */
      getList() {
        this.loading = true;
        listGoods(this.queryParams).then(response => {
          this.goodsList = response.rows;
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
          cid: undefined,
          sid: undefined,
          name: undefined,
          imgId: undefined,
          goodsImg: undefined,
          priceFalse: 0.00,
          goodsDescription: undefined,
          isProduct: '0',
          sellingPoint: undefined,
          stockTotal: 0,
          sort: 0,
          product: undefined,
          content: "",
          goodsStatus: '0',
          createTime: undefined,
          updateTime: undefined,
          createBy: undefined,
          updateBy: undefined,
          skuAndSpec: {
            specs: [],
            goodsSkus: [],
          },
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
        this.title = "添加商品";
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.loading = true;
        this.reset();
        const id = row.id || this.ids
        getGoods(id).then(response => {
          this.loading = false;
          this.form = response.data;
          this.open = true;
          this.title = "修改商品";
        });
      },
      /** 提交按钮 */
      submitForm() {
        console.log("当前表单参数：", this.form);
        this.$refs["form"].validate(valid => {
          if (valid) {
            let verify = this.myVerifyRule();
            console.log("verify", verify);
            if (!verify) {
              console.log("验证不通过");
              return;
            }
            this.form.sid = this.storeId;
            this.buttonLoading = true;
            if (this.form.id != null) {
              updateGoods(this.form).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              }).finally(() => {
                this.buttonLoading = false;
              });
            } else {
              addGoods(this.form).then(response => {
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
        if(row.id){
          if(row.goodsStatus !== '0'){
            this.$modal.msgError("请下架商品后删除")
            return;
          }
        }
        const ids = row.id || this.ids;
        this.$modal.confirm('是否确认删除商品编号为"' + ids + '"的数据项？').then(() => {
          this.loading = true;
          return delGoods(ids);
        }).then(() => {
          this.loading = false;
          this.getList();
          this.$modal.msgSuccess("删除成功");
        }).catch(() => {}).finally(() => {
          this.loading = false;
        });
      },
      categoryFormat(row, column) {
        for (let i = 0; i < this.categoryList.length; i++) {
          if (this.categoryList[i].id == row.cid) {
            return this.categoryList[i].valueStr;
          }
        }
      },
      statusFormat(row, column) {
        if (row.goodsStatus == 1) {
          return "上架";
        } else if (row.goodsStatus == 0) {
          return "下架";
        }
      },
      getCategoryList() {
        listTycCategory({
          keyStr: `goods_` + this.storeId
        }).then(response => {
          this.categoryList = response.rows;
        })
      },
      handleClick(tab, event) {
        // console.log(tab, event)
      },
      //规格动态添加
      handleAddSpecGroup() {
        console.log('length', this.form.skuAndSpec.specs.length);
        if (this.form.skuAndSpec.specs && this.form.skuAndSpec.specs.length > 2) {
          this.$modal.msgError("最多添加三个规格组");
          return;
        }
        this.form.skuAndSpec.specs.push({
          specName: '',
          specValues: [{
            specValue: '',
            specCuid: this.cuid()
          }]
        })
      },
      handleDeleteSpecGroup(index) {
        console.log('删除规格组index', index);
        this.form.skuAndSpec.specs.splice(index, 1);
        this.skuUpdate();
      },
      handleAddSpecValue(index) {
        console.log('新增规格值index', index);
        console.log("当前表单", this.form);
        let sum = 0;
        let multiply = 1;
        if (!this.form.skuAndSpec.specs[index].specValues) {
          this.form.skuAndSpec.specs[index].specValues = []
        }
        this.form.skuAndSpec.specs.forEach(spec => {
          if (spec.specValues) {
            multiply *= spec.specValues.length === 0 ? 1 : spec.specValues.length;
            sum += spec.specValues.length;
          }
        });
        console.log(`当前有${sum}个sku`);
        if (sum > 12 || multiply > 50) {
          this.$modal.msgError("注意,最多有50个sku,当前已有" + multiply + "个sku");
          return;
        }
        if (this.form.skuAndSpec.specs[index].specValues && this.form.skuAndSpec.specs[index].specValues.length > 10) {
          this.$modal.msgError("最多有十个规格值");
        }
        this.form.skuAndSpec.specs[index].specValues.push({
          specValue: '',
          specCuid: this.cuid()
        })
      },
      handleDeleteSpecValue(index, subIndex) {
        console.log('删除规格值index', index, subIndex);
        if (this.form.skuAndSpec.specs[index].specValues && this.form.skuAndSpec.specs[index].specValues.length < 2) {
          this.$modal.msgError("每个规格组，最少有一个规格值");
          return;
        }
        this.form.skuAndSpec.specs[index].specValues.splice(subIndex, 1);
        this.skuUpdate();
      },
      skuUpdate() {
        let skuList = this.recursion(this.form.skuAndSpec.specs)

        skuList.forEach(sku => {
          const idsStr = sku.specValueIds.join(",");
          let flag = false;
          this.form.skuAndSpec.goodsSkus.forEach(goodsSku => {
            if (goodsSku.specValueIds == idsStr || goodsSku.goodsSkuId == idsStr) {
              goodsSku.goodsProps = sku.goodsProps;
              flag = true;
            }
          })
          if (!flag) {
            this.form.skuAndSpec.goodsSkus.push({
              goodsProps: sku.goodsProps,
              specValueIds: idsStr,
              imageId: undefined,
              goodsPriceFalse: 0.00,
              stockNum: 0
            });
          }
        });
        let ii = this.form.skuAndSpec.goodsSkus.length;
        while (ii--) {
          let goodsSku = this.form.skuAndSpec.goodsSkus[ii];
          let flag = false;
          for (let i = 0; i < skuList.length; i++) {
            const sku = skuList[i];
            const idsStr = sku.specValueIds.join(",");
            if (goodsSku.specValueIds == idsStr || goodsSku.goodsSkuId == idsStr) {
              flag = true;
              break;
            }
          }
          if (!flag) {
            this.form.skuAndSpec.goodsSkus.splice(ii, 1);
          }
        }
        console.log("sku更新", this.form.skuAndSpec.goodsSkus);
        console.log("sku更新form", this.form);

      },
      recursion(specs, skuList = [], index = 0) {
        let newSkuList = [];
        if (specs[index].specName.length > 0 && specs[index].specValues && specs[index].specValues.length > 0) {
          specs[index].specValues.forEach(specValue => {
            let sku = [{
              specName: specs[index].specName,
              specValue: specValue.specValue
            }]
            let specValueIds = [specValue.specCuid || specValue.specValueId]
            if (skuList.length === 0) {
              // newSkuList.push(sku);
              newSkuList.push({
                goodsProps: sku,
                specValueIds
              });
            } else {
              skuList.forEach(orderSku => {
                let newSku = orderSku.goodsProps.concat(sku)
                let newSpecVIds = orderSku.specValueIds.concat(specValueIds)
                newSkuList.push({
                  goodsProps: newSku,
                  specValueIds: newSpecVIds
                });
              })
            }
          })
        } else {
          return skuList;
        }
        index++;
        if (index < specs.length) {
          return this.recursion(specs, newSkuList, index);
        }
        return newSkuList;
      },
      cuid(len = 8, radix = 16) {
        let chars = '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz'.split('');
        let uuid = [],
          i;
        radix = radix || chars.length;
        for (i = 0; i < len; i++) uuid[i] = chars[0 | Math.random() * radix];
        return uuid.join('');
      },
      objectSpanMethod({
        row,
        column,
        rowIndex,
        columnIndex
      }) {

      },
      handleBatchSet() {
        console.log("批量设置,", this.batch);
        if (this.batch.goodsPrice && this.batch.goodsPrice > 0) {
          console.log("this.batch.goodsPrice", this.batch.goodsPrice);
          this.form.skuAndSpec.goodsSkus.forEach(sku => {
            sku.goodsPriceFalse = this.batch.goodsPrice;
          })
        }
        if (this.batch.stockNum && this.batch.stockNum > 0) {
          console.log("this.batch.stockNum", this.batch.stockNum);
          this.form.skuAndSpec.goodsSkus.forEach(sku => {
            sku.stockNum = this.batch.stockNum;
          })
        }
      },
      myVerifyRule() {
        if (this.form.isProduct == '0') {
          if (!this.form.priceFalse || this.form.priceFalse == 0.00) {
            this.$modal.msgError("存在未设置价格的商品！")
            return false;
          }
          if (!this.form.stockTotal || this.form.stockTotal == 0) {
            this.$modal.msgError("存在未设置库存的商品!")
            return false;
          }
          return true;
        } else if (this.form.isProduct == '1') {
          for (let i = 0; i < this.form.skuAndSpec.goodsSkus.length; i++) {
            const sku = this.form.skuAndSpec.goodsSkus[i];
            if (!sku.goodsPriceFalse || sku.goodsPriceFalse == 0.00) {
              this.$modal.msgError("存在未设置价格的SKU!")
              return false;
            }
            if (!sku.stockNum || sku.stockNum == 0) {
              this.$modal.msgError("存在未设置库存的SKU!")
              return false;
            }
          }
          return true;
        } else {
          return false;
        }
      },
      imgCall(val) {
      for (let i in val) {
        this.form.goodsImg = val[i].url.replace("/xydj-admin", "");
      }
    },
    handleStatusChange(row) {
      console.log("status",row.goodsStatus);
      let text = row.goodsStatus === "0" ? "下架" : "上架";
      this.$modal.confirm('确认要"' + text + '""' + row.name + '"吗？').then(function() {
        return changeGoodsStatus(row.id, row.goodsStatus);
      }).then(() => {
        this.$modal.msgSuccess(text + "成功");
      }).catch(function() {
        row.status = row.status === "0" ? "1" : "0";
      });
    },
    }
  }

</script>
<style scoped>
  .spec-group {
    width: 100%;
    margin-bottom: 15px;
  }

  .spec-group-item {
    background: #d6d6d6;
    padding: 7px 12px;
  }

  .spec-value-item {
    background: #e4e4e4;
    padding: 7px 12px;
  }

</style>
