<template>
  <div class="app-container">
    <v-search :rule="rule" :span="8" display-mode="mode2" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>
    <div class="table-container">
      <el-table ref="productCateTable"
                style="width: 100%"
                :data="list"
                v-loading="listLoading" border>
        <el-table-column label="编号" width="100" align="center">
          <template slot-scope="scope">{{scope.row.id}}</template>
        </el-table-column>
        <el-table-column label="分类名称" align="center">
          <template slot-scope="scope">{{scope.row.name}}</template>
        </el-table-column>
        <el-table-column label="级别" width="100" align="center">
          <template slot-scope="scope">{{scope.row.level | levelFilter}}</template>
        </el-table-column>
        <el-table-column label="商品数量" width="100" align="center">
          <template slot-scope="scope">{{scope.row.productCount }}</template>
        </el-table-column>
        <el-table-column label="数量单位" width="100" align="center">
          <template slot-scope="scope">{{scope.row.productUnit }}</template>
        </el-table-column>
        <el-table-column label="导航栏" width="100" align="center">
          <template slot-scope="scope">
            <el-switch
              @change="handleNavStatusChange(scope.$index, scope.row)"
              :active-value="1"
              :inactive-value="0"
              v-model="scope.row.navStatus">
            </el-switch>
          </template>
        </el-table-column>
        <el-table-column label="是否显示" width="100" align="center">
          <template slot-scope="scope">
            <el-switch
              @change="handleShowStatusChange(scope.$index, scope.row)"
              :active-value="1"
              :inactive-value="0"
              v-model="scope.row.showStatus">
            </el-switch>
          </template>
        </el-table-column>
        <el-table-column label="排序" width="100" align="center">
          <template slot-scope="scope">{{scope.row.sort }}</template>
        </el-table-column>
        <el-table-column label="设置" width="200" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              :disabled="scope.row.level | disableNextLevel"
              @click="handleShowNextLevel(scope.$index, scope.row)">查看下级
            </el-button>
            <el-button
              size="mini"
              @click="handleTransferProduct(scope.$index, scope.row)">转移商品
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              @click="handleUpdate(scope.$index, scope.row)">编辑
            </el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelete(scope.$index, scope.row)">删除
            </el-button>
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
  </div>
</template>

<script>
  import Pagination from '@/components/Pagination'

  export default {
    name: "productCateList",
    components: {Pagination},
    data() {
      return {
        list: null,
        total: 0,
        listLoading: true,
        listQuery: {
          page: 1,
          limit: 10,
          queryRequest: {},
        },
        rule: [
          {
            type: "input",
            field: "name",
            title: "分类名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入商品分类名称',
            },
            col: {
              span: 24
            }
          }
        ],
        parentId: 0,
        customButtonOptions: [],
      }
    },
    created() {
      this.resetParentId();
      this.listInfo();
    },
    watch: {
      $route(route) {
        this.resetParentId();
        this.listInfo();
      }
    },
    methods: {
      resetParentId() {
        this.listQuery.pageNum = 1;
        if (this.$route.query.parentId != null) {
          this.parentId = this.$route.query.parentId;
          this.customButtonOptions = [{
            label: "添加商品分类",
            icon: "el-icon-plus",
            type: "success"
          },
            {
              label: "返回",
              icon: "el-icon-refresh-left",
              type: "success"
            },]
        } else {
          this.parentId = 0;
          this.customButtonOptions = [
            {
              label: "添加商品分类",
              icon: "el-icon-plus",
              type: "success"
            },
          ]
        }
      },
      handleAddProductCate() {
        this.$router.push('/pms/addProductCate');
      },
      listInfo() {
        this.listLoading = true;
        this.$api.pms_productCategory.listInfo(this.parentId, this.listQuery).then(response => {
          this.listLoading = false;
          this.list = response.list;
          this.total = response.total;
        });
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
      onCustomButtonClick(index) {
        if (0 === index) {
          this.handleAddProductCate();
        }
        if (1 === index) {
          this.$router.back();
        }
      },
      handleNavStatusChange(index, row) {
        let data = new URLSearchParams();
        let ids = [];
        ids.push(row.id)
        data.append('ids', ids);
        data.append('navStatus', row.navStatus);
        this.$api.pms_productCategory.updateNavStatus(data).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        });
      },
      handleShowStatusChange(index, row) {
        let data = new URLSearchParams();
        let ids = [];
        ids.push(row.id)
        data.append('ids', ids);
        data.append('showStatus', row.showStatus);
        this.$api.pms_productCategory.updateShowStatus(data).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        });
      },
      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listInfo()
      },
      handleShowNextLevel(index, row) {
        this.$router.push({path: '/pms/productCate', query: {parentId: row.id}})
      },
      handleTransferProduct(index, row) {
        console.log('handleAddProductCate');
      },
      handleUpdate(index, row) {
        this.$router.push({path: '/pms/updateProductCate', query: {id: row.id}});
      },
      handleDelete(index, row) {
        this.$confirm('是否要删除该品牌', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.pms_productCategory.delete(row.id).then(response => {
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1000
            });
            this.listInfo();
          });
        });
      }
    },
    filters: {
      levelFilter(value) {
        if (value === 0) {
          return '一级';
        } else if (value === 1) {
          return '二级';
        }
      },
      disableNextLevel(value) {
        if (value === 0) {
          return false;
        } else {
          return true;
        }
      }
    }
  }
</script>

<style scoped>

</style>
