<template> 
  <div class="app-container">
    <v-search :rule="rule" :span="12" display-mode="mode2" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>

    <div class="table-container">
      <el-table ref="productAttrTable"
                :data="list"
                style="width: 100%"
                @selection-change="handleSelectionChange"
                v-loading="listLoading"
                border>
        <el-table-column type="selection" width="60" align="center"></el-table-column>
        <el-table-column label="编号" width="100" align="center">
          <template slot-scope="scope">{{scope.row.id}}</template>
        </el-table-column>
        <el-table-column label="属性名称" width="140" align="center">
          <template slot-scope="scope">{{scope.row.name}}</template>
        </el-table-column>
        <el-table-column label="商品类型" width="140" align="center">
          <template slot-scope="scope">{{$route.query.cname}}</template>
        </el-table-column>
        <el-table-column label="属性是否可选" width="120" align="center">
          <template slot-scope="scope">{{scope.row.selectType|selectTypeFilter}}</template>
        </el-table-column>
        <el-table-column label="属性值的录入方式" width="150" align="center">
          <template slot-scope="scope">{{scope.row.inputType|inputTypeFilter}}</template>
        </el-table-column>
        <el-table-column label="可选值列表" align="center">
          <template slot-scope="scope">{{scope.row.inputList}}</template>
        </el-table-column>
        <el-table-column label="排序" width="100" align="center">
          <template slot-scope="scope">{{scope.row.sort}}</template>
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
  import {fetchList, deleteProductAttr} from '@/api/productAttr'
  import Pagination from '@/components/Pagination'

  export default {
    name: 'productAttrList',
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
          data: {
            type: this.$route.query.type,
            cid: this.$route.query.cid
          }
        },
        rule: [
          {
            type: "input",
            field: "name",
            title: "属性名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入属性名称',
            },
            col: {
              span: 12
            }
          }, {
            type: "input",
            field: "id",
            title: "属性编号",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入属性编号',
            },
            col: {
              span: 12
            }
          },
        ],
        customButtonOptions: [
          {
            label: "添加属性",
            icon: "el-icon-plus",
            type: "success"
          },
          {
            label: "批量操作",
            btntype: "dropdown",
            icon: "el-icon-share",
            type: "success",
            items: [
              {
                value: "a",
                label: "批量删除",
                permission: []
              }
            ]
          },
          {
            label: "返回",
            icon: "el-icon-refresh-left",
            type: "success"
          },
        ],
        operateType: null,
        multipleSelection: [],
        operates: [
          {
            label: "删除",
            value: "deleteProductAttr"
          }
        ]
      }
    },
    created() {
      this.listInfo();
    },
    methods: {
      listInfo() {
        this.listLoading = true;
        this.$api.pms_productAttribute.listInfo(this.listQuery).then(response => {
          this.listLoading = false;
          this.list = response.list;
          this.total = response.total;
        });
      },
      addProductAttr() {
        this.$router.push({
          path: '/pms/addProductAttr',
          query: {cid: this.$route.query.cid, type: this.$route.query.type}
        });
      },
      handleSelectionChange(val) {
        this.multipleSelection = val;
      },
      handleBatchDelete() {
        if (this.multipleSelection < 1) {
          this.$message({
            message: '请选择一条记录',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        let ids = [];
        for (let i = 0; i < this.multipleSelection.length; i++) {
          ids.push(this.multipleSelection[i].id);
        }
        this.handleDeleteProductAttr(ids);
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
      handleUpdate(index, row) {
        this.$router.push({path: '/pms/updateProductAttr', query: {id: row.id}});
      },
      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listInfo()
      },
      handleDeleteProductAttr(ids) {
        this.$confirm('是否要删除该属性', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          let data = new URLSearchParams();
          data.append("ids", ids);
          this.$api.pms_productAttribute.deleteBatch(data).then(response => {
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1000
            });
            this.listInfo();
          });
        });
      },
      onCustomButtonClick(index) {
        if (0 === index) {
          this.addProductAttr();
        }
        if ('a' === index) {
          this.handleBatchDelete();
        }
        if (2 === index) {
          this.black();
        }
      },
      black() {
        this.$router.back();
      },
      handleDelete(index, row) {
        let ids = [];
        ids.push(row.id);
        this.handleDeleteProductAttr(ids);
      },
    },
    filters: {
      inputTypeFilter(value) {
        if (value === 1) {
          return '从列表中选取';
        } else {
          return '手工录入'
        }
      },
      selectTypeFilter(value) {
        if (value === 1) {
          return '单选';
        } else if (value === 2) {
          return '多选';
        } else {
          return '唯一'
        }
      },
    }
  }
</script>

<style rel="stylesheet/scss" lang="scss" scoped>

</style>


