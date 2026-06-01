<template> 
  <div class="app-container">
    <v-search :rule="rule" :span="24" display-mode="mode1" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>
    <div class="table-container">
      <el-table ref="productTable"
                :data="list"
                style="width: 100%"
                @selection-change="handleSelectionChange"
                v-loading="listLoading"
                border>
        <el-table-column type="selection" width="60" align="center"></el-table-column>
        <el-table-column label="序号" width="55" type="index" align="center"></el-table-column>
        <el-table-column label="商品编号" width="100" align="center">
          <template slot-scope="scope">{{scope.row.id}}</template>
        </el-table-column>
        <el-table-column label="商品图片" width="120" align="center">
          <template slot-scope="scope"><img style="height: 80px" :src="scope.row.pic"></template>
        </el-table-column>
        <el-table-column label="商品名称" align="center">
          <template slot-scope="scope">
            <p>{{scope.row.name}}</p>
            <p>品牌：{{scope.row.brandName}}</p>
          </template>
        </el-table-column>
        <el-table-column label="价格/货号" width="120" align="center">
          <template slot-scope="scope">
            <p>价格：￥{{scope.row.price}}</p>
            <p>货号：{{scope.row.productSn}}</p>
          </template>
        </el-table-column>
        <el-table-column label="标签" width="140" align="center">
          <template slot-scope="scope">
            <p>上架：
              <el-switch
                @change="handlePublishStatusChange(scope.$index, scope.row)"
                :active-value="1"
                :inactive-value="0"
                v-model="scope.row.publishStatus">
              </el-switch>
            </p>
            <p>新品：
              <el-switch
                @change="handleNewStatusChange(scope.$index, scope.row)"
                :active-value="1"
                :inactive-value="0"
                v-model="scope.row.newStatus">
              </el-switch>
            </p>
            <p>推荐：
              <el-switch
                @change="handleRecommendStatusChange(scope.$index, scope.row)"
                :active-value="1"
                :inactive-value="0"
                v-model="scope.row.recommandStatus">
              </el-switch>
            </p>
          </template>
        </el-table-column>
        <el-table-column label="排序" width="100" align="center">
          <template slot-scope="scope">{{scope.row.sort}}</template>
        </el-table-column>
        <el-table-column label="SKU库存" width="100" align="center">
          <template slot-scope="scope">
            <el-button type="primary" icon="el-icon-edit" @click="handleShowSkuEditDialog(scope.$index, scope.row)"
                       circle></el-button>
          </template>
        </el-table-column>
        <el-table-column label="销量" width="100" align="center">
          <template slot-scope="scope">{{scope.row.sale}}</template>
        </el-table-column>
        <el-table-column label="审核状态" width="100" align="center">
          <template slot-scope="scope">
            <p>{{scope.row.verifyStatus | verifyStatusFilter}}</p>
            <p>
              <el-button
                type="text"
                @click="handleShowVerifyDetail(scope.$index, scope.row)">审核详情
              </el-button>
            </p>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
          <template slot-scope="scope">
            <p>
              <el-button
                size="mini"
                @click="handleShowProduct(scope.$index, scope.row)">查看
              </el-button>
              <el-button
                size="mini"
                @click="handleUpdateProduct(scope.$index, scope.row)">编辑
              </el-button>
            </p>
            <p>
              <el-button
                size="mini"
                @click="handleShowLog(scope.$index, scope.row)">日志
              </el-button>
              <el-button
                size="mini"
                type="danger"
                @click="handleDelete(scope.$index, scope.row)">删除
              </el-button>
            </p>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="pagination-container">
      <pagination v-show="total>0"
                  :total="total"
                  :page.sync="listQuery.page"
                  :limit.sync="listQuery.limit"
                  @pagination="listInfo()"/>
    </div>
    <el-dialog
      title="编辑货品信息"
      :visible.sync="editSkuInfo.dialogVisible"
      width="40%">
      <span>商品货号：</span>
      <span>{{editSkuInfo.productSn}}</span>
      <el-input placeholder="按sku编号搜索" v-model="editSkuInfo.keyword" size="small" style="width: 50%;margin-left: 20px">
        <el-button slot="append" icon="el-icon-search" @click="handleSearchEditSku"></el-button>
      </el-input>
      <el-table style="width: 100%;margin-top: 20px"
                :data="editSkuInfo.stockList"
                border>
        <el-table-column
          label="SKU编号"
          align="center">
          <template slot-scope="scope">
            <el-input v-model="scope.row.skuCode"></el-input>
          </template>
        </el-table-column>
        <el-table-column
          v-for="(item,index) in editSkuInfo.productAttr"
          :label="item.name"
          :key="item.id"
          align="center">
          <template slot-scope="scope">
            {{getProductSkuSp(scope.row,index)}}
          </template>
        </el-table-column>
        <el-table-column
          label="销售价格"
          width="80"
          align="center">
          <template slot-scope="scope">
            <el-input v-model="scope.row.price"></el-input>
          </template>
        </el-table-column>
        <el-table-column
          label="商品库存"
          width="80"
          align="center">
          <template slot-scope="scope">
            <el-input v-model="scope.row.stock"></el-input>
          </template>
        </el-table-column>
        <el-table-column
          label="库存预警值"
          width="100"
          align="center">
          <template slot-scope="scope">
            <el-input v-model="scope.row.lowStock"></el-input>
          </template>
        </el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
        <el-button @click="editSkuInfo.dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleEditSkuConfirm">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>
<script>
  import Pagination from '@/components/Pagination'

  const defaultListQuery = {
    keyword: null,
    pageNum: 1,
    pageSize: 5,
    publishStatus: null,
    verifyStatus: null,
    productSn: null,
    productCategoryId: null,
    brandId: null
  };
  export default {
    name: "productList",
    components: {Pagination},
    data() {
      return {
        editSkuInfo: {
          dialogVisible: false,
          productId: null,
          productSn: '',
          productAttributeCategoryId: null,
          stockList: [],
          productAttr: [],
          keyword: null
        },
        customButtonOptions: [
          {
            label: "添加商品",
            icon: "el-icon-plus",
            type: "success"
          },
          {
            label: "批量操作",
            btntype: "dropdown",
            icon: "el-icon-share",
            type: "warning",
            items: [
              {
                value: "a",
                label: "商品上架",
                permission: []
              }, {
                value: "b",
                label: "商品下架",
                permission: []
              }, {
                value: "c",
                label: "设为推荐",
                permission: []
              }, {
                value: "d",
                label: "取消推荐",
                permission: []
              }, {
                value: "e",
                label: "设为新品",
                permission: []
              }, {
                value: "f",
                label: "取消新品",
                permission: []
              },
              {
                value: "g",
                label: "批量删除",
                permission: []
              },
            ]
          },
        ],
        rule: [
          {
            type: "input",
            field: "name",
            title: "商品名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入商品名称',
            },
            col: {
              span: 8
            }
          }, {
            type: "input",
            field: "product_sn",
            title: "商品货号",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入商品货号',
            },
            col: {
              span: 8
            }
          },
          {
            type: "cascader",
            field: "product_category_id",
            dataurl: "/tomato-admin/productCategory/list-withChildren",
            title: "商品分类",
            props: {
              type: "text",
              style: "width:100%",
              op: "=",
              showAllLevels: false,
              props: {
                value: 'id',
                label: 'name',
                children: 'children',
                checkStrictly: true // 可以选择任意一级选项
              },
              options: [],
              value: ''
            },
            col: {
              span: 8
            }
          },
          {
            type: "select",
            field: "brand_id",
            title: "商品品牌",
            options: [],
            props: {
              multiple: false,
              style: "width:100%"
            },
            col: {
              span: 8
            }
          },
          {
            type: "select",
            field: "publish_status",
            title: "上架状态",
            options: [
              {value: '', label: '全部'}, {value: '0', label: '下架'}, {value: '1', label: '上架'},
            ],
            props: {
              multiple: false,
              style: "width:100%"
            },
            col: {
              span: 8
            }
          },
          {
            type: "select",
            field: "verify_status",
            title: "审核状态",
            options: [
              {value: '', label: '全部'},
              {value: '0', label: '未审核'},
              {value: '1', label: '审核通过'},
              {value: '2', label: '审核不通过'},
            ],
            props: {
              multiple: false,
              style: "width:100%"
            },
            col: {
              span: 8
            }
          },

        ],

        operateType: null,
        listQuery: {
          page: 1,
          limit: 10,
          queryRequest: {},
          data: {}
        },
        list: null,
        total: 0,
        listLoading: true,
        selectProductCateValue: null,
        multipleSelection: [],
        productCateOptions: [],
        brandOptions: [],
        publishStatusOptions: [{
          value: 1,
          label: '上架'
        }, {
          value: 0,
          label: '下架'
        }],
        verifyStatusOptions: [{
          value: 1,
          label: '审核通过'
        }, {
          value: 0,
          label: '未审核'
        }]
      }
    },
    created() {
      this.listInfo();
      this.getBrandList();
    },
    watch: {
      selectProductCateValue: function (newValue) {
        if (newValue != null && newValue.length == 2) {
          this.listQuery.productCategoryId = newValue[1];
        } else {
          this.listQuery.productCategoryId = null;
        }

      }
    },
    filters: {
      verifyStatusFilter(value) {
        if (value === 1) {
          return '审核通过';
        } else {
          return '未审核';
        }
      }
    },
    methods: {
      getProductSkuSp(row, index) {
        let spData = JSON.parse(row.spData);
        if (spData != null && index < spData.length) {
          return spData[index].value;
        } else {
          return null;
        }
      },
      listInfo() {
        this.listLoading = true;
        this.$api.pms_product.listInfo(this.listQuery).then(res => {
          this.listLoading = false;
          this.list = res.list;
          this.total = res.total;
        })
      },
      getBrandList() {
        this.$api.pms_brand.listInfo({page: 1, limit: 1000, queryRequest: {}}).then(response => {
          this.brandOptions = [];
          let brandList = response.list;
          for (let i = 0; i < brandList.length; i++) {
            this.brandOptions.push({label: brandList[i].name, value: brandList[i].id});
          }
          this.rule[3].options=this.brandOptions;
        });
      },
      getProductCateList() {
        this.$api.pms_productCategory.listWithChildren().then(response => {
          let list = response;
          this.productCateOptions = [];
          for (let i = 0; i < list.length; i++) {
            let children = [];
            if (list[i].children != null && list[i].children.length > 0) {
              for (let j = 0; j < list[i].children.length; j++) {
                children.push({label: list[i].children[j].name, value: list[i].children[j].id});
              }
            }
            this.productCateOptions.push({label: list[i].name, value: list[i].id, children: children});
          }
          this.rule[2].props.options = this.productCateOptions
        });
      },
      handleShowSkuEditDialog(index, row) {
        this.editSkuInfo.dialogVisible = true;
        this.editSkuInfo.productId = row.id;
        this.editSkuInfo.productSn = row.productSn;
        this.editSkuInfo.productAttributeCategoryId = row.productAttributeCategoryId;
        this.editSkuInfo.keyword = null;
        this.$api.pms_skuStock.getSkuStockById(row.id, {keyword: this.editSkuInfo.keyword}).then(response => {
          this.editSkuInfo.stockList = response;
        });
        if (row.productAttributeCategoryId != null) {
          let listQuery = {
            page: 1,
            limit: 1000,
            queryRequest: {},
            data: {
              type: 0,
              cid: row.productAttributeCategoryId
            }
          };
          this.$api.pms_productAttribute.listInfo(listQuery).then(response => {
            this.editSkuInfo.productAttr = response.list;
          });
        }
      },
      handleSearchEditSku() {
        this.$api.pms_skuStock.getSkuStockById(this.editSkuInfo.productId, {keyword: this.editSkuInfo.keyword}).then(response => {
          this.editSkuInfo.stockList = response;
        });
      },
      handleEditSkuConfirm() {
        if (this.editSkuInfo.stockList == null || this.editSkuInfo.stockList.length <= 0) {
          this.$message({
            message: '暂无sku信息',
            type: 'warning',
            duration: 1000
          });
          return
        }
        this.$confirm('是否要进行修改', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.pms_skuStock.update(this.editSkuInfo.productId, this.editSkuInfo.stockList).then(response => {
            this.$message({
              message: '修改成功',
              type: 'success',
              duration: 1000
            });
            this.editSkuInfo.dialogVisible = false;
          });
        });
      },
      handleSearchList() {
        this.listQuery.pageNum = 1;
        this.listInfo();
      },
      handleAddProduct() {
        this.$router.push({path: '/pms/addProduct'});
      },
      handleSizeChange(val) {
        this.listQuery.pageNum = 1;
        this.listQuery.pageSize = val;
        this.listInfo();
      },
      handleCurrentChange(val) {
        this.listQuery.pageNum = val;
        this.listInfo();
      },
      handleSelectionChange(val) {
        this.multipleSelection = val;
      },
      handlePublishStatusChange(index, row) {
        let ids = [];
        ids.push(row.id);
        this.updatePublishStatus(row.publishStatus, ids);
      },
      handleNewStatusChange(index, row) {
        let ids = [];
        ids.push(row.id);
        this.updateNewStatus(row.newStatus, ids);
      },
      handleRecommendStatusChange(index, row) {
        let ids = [];
        ids.push(row.id);
        this.updateRecommendStatus(row.recommandStatus, ids);
      },
      handleResetSearch() {
        this.selectProductCateValue = [];
        this.listQuery = Object.assign({}, defaultListQuery);
      },
      handleDelete(index, row) {
        this.$confirm('是否要进行删除操作?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          let ids = [];
          ids.push(row.id);
          this.updateDeleteStatus(1, ids);
        });
      },
      handleUpdateProduct(index, row) {
        this.$router.push({path: '/pms/updateProduct', query: {id: row.id}});
      },
      handleShowProduct(index, row) {
        console.log("handleShowProduct", row);
      },
      handleShowVerifyDetail(index, row) {
        console.log("handleShowVerifyDetail", row);
      },
      handleShowLog(index, row) {
        console.log("handleShowLog", row);
      },
      updatePublishStatus(publishStatus, ids) {
        let params = new URLSearchParams();
        params.append('ids', ids);
        params.append('publishStatus', publishStatus);
        this.$api.pms_product.updatePublishStatus(params).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
          this.listInfo()
        });
      },
      updateNewStatus(newStatus, ids) {
        let params = new URLSearchParams();
        params.append('ids', ids);
        params.append('newStatus', newStatus);
        this.$api.pms_product.updateNewStatus(params).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
          this.listInfo()
        });
      },
      updateRecommendStatus(recommendStatus, ids) {
        let params = new URLSearchParams();
        params.append('ids', ids);
        params.append('recommendStatus', recommendStatus);
        this.$api.pms_product.updateRecommendStatus(params).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
          this.listInfo()
        });
      },
      onCustomButtonClick(index) {
        if (0 === index) {
          this.handleAddProduct();
          return;
        }
        if (this.multipleSelection == null || this.multipleSelection.length < 1) {
          this.$message({
            message: '请选择要操作的商品',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        let ids = [];
        for (let i = 0; i < this.multipleSelection.length; i++) {
          ids.push(this.multipleSelection[i].id);
        }
        if ('a' === index) {
          this.updatePublishStatus(1, ids);
        }
        if ('b' === index) {
          this.updatePublishStatus(0, ids);
        }
        if ('c' === index) {
          this.updateRecommendStatus(1, ids);
        }
        if ('d' === index) {
          this.updateRecommendStatus(0, ids);
        }
        if ('e' === index) {
          this.updateNewStatus(1, ids);
        }
        if ('f' === index) {
          this.updateNewStatus(0, ids);
        }
        if ('g' === index) {
          this.updateDeleteStatus(1, ids);
        }
        this.listInfo();
      },
      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listInfo()
      },
      updateDeleteStatus(deleteStatus, ids) {
        let params = new URLSearchParams();
        params.append('ids', ids);
        params.append('deleteStatus', deleteStatus);
        this.$api.pms_product.updateDeleteStatus(params).then(response => {
          this.$message({
            message: '删除成功',
            type: 'success',
            duration: 1000
          });
        });
        this.listInfo();
      }
    }
  }
</script>
<style></style>


