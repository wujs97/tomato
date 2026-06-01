<template> 
  <div class="app-container">
    <v-search :rule="rule" :span="12" display-mode="mode2" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>
    <div class="table-container">
      <el-table ref="brandTable"
                :data="list"
                style="width: 100%"
                @selection-change="handleSelectionChange"
                v-loading="listLoading"
                border>
        <el-table-column type="selection" width="60" align="center"></el-table-column>
        <el-table-column label="序号" width="55" type="index" align="center"></el-table-column>
        <el-table-column label="品牌名称" align="center">
          <template slot-scope="scope">{{scope.row.name}}</template>
        </el-table-column>
        <el-table-column label="品牌首字母"  align="center">
          <template slot-scope="scope">{{scope.row.firstLetter}}</template>
        </el-table-column>
        <el-table-column label="图标logo"  align="center">
          <template slot-scope="scope">  <img :src="scope.row.logo" width="100px" height="50px"></template>

        </el-table-column>
        <el-table-column label="排序"  align="center">
          <template slot-scope="scope">{{scope.row.sort}}</template>
        </el-table-column>
        <el-table-column label="品牌制造商"  align="center">
          <template slot-scope="scope">
            <el-switch
              @change="handleFactoryStatusChange(scope.$index, scope.row)"
              :active-value="1"
              :inactive-value="0"
              v-model="scope.row.factoryStatus">
            </el-switch>
          </template>
        </el-table-column>
        <el-table-column label="显示品牌"  align="center">
          <template slot-scope="scope">
            <el-switch
              @change="handleShowStatusChange(scope.$index, scope.row)"
              :active-value="1"
              :inactive-value="0"
              v-model="scope.row.showStatus">
            </el-switch>
          </template>
        </el-table-column>
       <!-- <el-table-column label="相关" width="220" align="center">
          <template slot-scope="scope">
            <span>商品：</span>
            <el-button
              size="mini"
              type="text"
              @click="getProductList(scope.$index, scope.row)">100
            </el-button>
            <span>评价：</span>
            <el-button
              size="mini"
              type="text"
              @click="getProductCommentList(scope.$index, scope.row)">1000
            </el-button>
          </template>
        </el-table-column>-->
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
      <pagination v-show="total>0"
                  :total="total"
                  :page.sync="listQuery.page"
                  :limit.sync="listQuery.limit"
                  @pagination="listInfo()"/>
    </div>


  </div>
</template>
<script>
  import {fetchList, updateShowStatus, updateFactoryStatus, deleteBrand} from '@/api/prefrenceArea'
  import Pagination from '@/components/Pagination'
  export default {
    name: 'brandList',
    components: {Pagination},
    data() {
      return {
        rule: [
          {
            type: "input",
            field: "name",
            title: "品牌名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入品牌名称',
            },
            col: {
              span: 10
            }
          },
          {
            type: "select",
            field: "factory_status",
            title: "品牌制造商",
            options: [
              {value: '', label: '全部'}, {value: '1', label: '是'}, {value: '0', label: '否'}
            ],
            props: {
              multiple: false,
              style: "width:100%"
            },
            col: {
              span: 7
            }
          },{
            type: "select",
            field: "show_status",
            title: "显示品牌",
            options: [
              {value: '', label: '全部'}, {value: '1', label: '展示'}, {value: '0', label: '不展示'}
            ],
            props: {
              multiple: false,
              style: "width:100%"
            },
            col: {
              span: 7
            }
          },
        ],
        customButtonOptions: [
          {
            label: "显示品牌",
            icon: "el-icon-open",
            type: "success"
          },
          {
            label: "隐藏品牌",
            icon: "el-icon-turn-off",
            type: "warning"
          },
          {
            label: "新增品牌",
            icon: "el-icon-plus",
            type: "success"
          }
        ],
        operateType: null,
        listQuery: {
          page: 1,
          limit: 10,
          queryRequest: {}
        },
        list: null,
        total: null,
        listLoading: true,
        multipleSelection: []
      }
    },
    created() {
      this.listInfo();
    },
    methods: {
      listInfo() {
        this.listLoading = true;
        this.$api.pms_brand.listInfo(this.listQuery).then(response => {
          this.listLoading = false;
          this.list = response.list;
          this.total = response.total;
        })
      },
      handleSelectionChange(val) {
        this.multipleSelection = val;
      },
      handleUpdate(index, row) {
        this.$router.push({path: '/pms/updateBrand', query: {id: row.id}})
      },
      handleDelete(index, row) {
        this.$confirm('是否要删除该品牌', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.pms_brand.delete(row.id).then(response => {
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1000
            });
            this.listInfo();
          });
        });
      },
      getProductList(index, row) {
        console.log(index, row);
      },
      getProductCommentList(index, row) {
        console.log(index, row);
      },
      handleFactoryStatusChange(index, row) {
        var data = new URLSearchParams();
        data.append("ids", row.id);
        data.append("factoryStatus", row.factoryStatus);
        this.$api.pms_brand.factoryStatus(data).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        }).catch(error => {
          if (row.factoryStatus === 0) {
            row.factoryStatus = 1;
          } else {
            row.factoryStatus = 0;
          }
        });
      },
      
      handleShowStatusChange(index, row) {
        let data = new URLSearchParams();
        ;
        data.append("ids", row.id);
        data.append("showStatus", row.showStatus);
        this.$api.pms_brand.showStatus(data).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        }).catch(error => {
          if (row.showStatus === 0) {
            row.showStatus = 1;
          } else {
            row.showStatus = 0;
          }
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
      searchBrandList() {
        this.listQuery.pageNum = 1;
        this.listInfo();
      },
      onCustomButtonClick(index) {
        if (index === 0) {
          this.handleBatchOperate("showBrand")
        }else if (index===1){
          this.handleBatchOperate("hideBrand")
        }
        else if (index===2){
          this.addBrand()
        }
      },

      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listInfo()

      },
      handleBatchOperate(type) {
        console.log(this.multipleSelection);
        if (this.multipleSelection < 1) {
          this.$message({
            message: '请选择一条记录',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        let showStatus = 0;
        if (type === 'showBrand') {
          showStatus = 1;
        } else if (type === 'hideBrand') {
          showStatus = 0;
        } else {
          this.$message({
            message: '请选择批量操作类型',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        let ids = [];
        for (let i = 0; i < this.multipleSelection.length; i++) {
          ids.push(this.multipleSelection[i].id);
        }
        let data = new URLSearchParams();
        data.append("ids", ids);
        data.append("showStatus", showStatus);
        this.$api.pms_brand.showStatus(data).then(response => {
          this.listInfo();
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        });
      },
      addBrand() {
        this.$router.push({path: '/pms/addBrand'})
      }
    }
  }
</script>
<style rel="stylesheet/scss" lang="scss" scoped>


</style>


