<template> 
  <div class="app-container">
    <v-search :rule="rule" :span="15" display-mode="mode2" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>

    <div class="table-container">
      <el-table ref="productAttrCateTable"
                style="width: 100%"
                :data="list"
                v-loading="listLoading"
                border>
        <el-table-column label="序号" width="55" type="index" align="center"></el-table-column>

        <el-table-column label="属性分类编号" width="100" align="center">
          <template slot-scope="scope">{{scope.row.id}}</template>
        </el-table-column>
        <el-table-column label="属性分类名称" align="center">
          <template slot-scope="scope">{{scope.row.name}}</template>
        </el-table-column>
        <el-table-column label="属性数量" width="200" align="center">
          <template slot-scope="scope">{{scope.row.attributeCount==null?0:scope.row.attributeCount}}</template>
        </el-table-column>
        <el-table-column label="参数数量" width="200" align="center">
          <template slot-scope="scope">{{scope.row.paramCount==null?0:scope.row.paramCount}}</template>
        </el-table-column>
        <el-table-column label="设置" width="200" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              @click="getAttrList(scope.$index, scope.row)">属性列表
            </el-button>
            <el-button
              size="mini"
              @click="getParamList(scope.$index, scope.row)">参数列表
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
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      :before-close="handleClose()"
      width="30%">
      <el-form ref="productAttrCatForm" :model="productAttrCate" :rules="rules" label-width="120px">
        <el-form-item label="属性分类名称" prop="name">
          <el-input v-model="productAttrCate.name" auto-complete="off"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleConfirm('productAttrCatForm')">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>
<script>
  import Pagination from '@/components/Pagination'

  export default {
    name: 'productAttrCateList',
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
            type: '',
            cid: ''
          }
        },
        dialogVisible: false,
        dialogTitle: '',
        productAttrCate: {
          name: '',
          id: null
        },
        customButtonOptions: [
          {
            label: "添加属性分类",
            icon: "el-icon-plus",
            type: "success"
          },
        ],
        rule: [
          {
            type: "input",
            field: "name",
            title: "类型名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入属性类型名称',
            },
            col: {
              span: 12
            }
          }, {
            type: "input",
            field: "id",
            title: "类型编号",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入属性类型编号',
            },
            col: {
              span: 12
            }
          },
        ],
        rules: {
          name: [
            {required: true, message: '请输入属性分类名称', trigger: 'blur'}
          ]
        }
      }
    },
    created() {
      this.listInfo();
    },
    methods: {
      listInfo() {
        this.listLoading = true;
        this.$api.pms_productAttribute_category.listInfo(this.listQuery).then(response => {
          this.listLoading = false;
          this.list = response.list;
          this.total = response.total;
        });
      },
      addProductAttrCate() {
        this.dialogVisible = true;
        this.dialogTitle = "添加属性分类";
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
      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listInfo()
      },
      handleDelete(index, row) {
        this.$confirm('是否要删除该属性分类', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.pms_productAttribute_category.delete(row.id, {}).then(response => {
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1000
            });
            this.listInfo();
          });
        });
      },
      handleUpdate(index, row) {
        this.dialogVisible = true;
        this.dialogTitle = "编辑属性分类";
        this.productAttrCate.name = row.name;
        this.productAttrCate.id = row.id;
      },
      getAttrList(index, row) {
        this.$router.push({path: '/pms/productAttrList', query: {cid: row.id, cname: row.name, type: 0}})
      },
      getParamList(index, row) {
        this.$router.push({path: '/pms/productAttrList', query: {cid: row.id, cname: row.name, type: 1}})
      },
      handleConfirm(formName) {
        this.$refs[formName].validate((valid) => {
          if (valid) {
            let data = new URLSearchParams();
            data.append("name", this.productAttrCate.name);
            if (this.dialogTitle === "添加属性分类") {
              this.$api.pms_productAttribute_category.add(data).then(response => {
                this.$message({
                  message: '添加成功',
                  type: 'success',
                  duration: 1000
                });
                this.dialogVisible = false;
                this.listInfo();
              });
            } else {
              this.$api.pms_productAttribute_category.update(this.productAttrCate.id, data).then(response => {
                this.$message({
                  message: '修改成功',
                  type: 'success',
                  duration: 1000
                });
                this.dialogVisible = false;
                this.listInfo();
              });
            }
          } else {
            console.log('error submit!!');
            return false;
          }
        });
      },
      onCustomButtonClick(index) {
        if (0 === index) {
          this.addProductAttrCate();
        }
      },
      handleClose() {
        if (!this.dialogVisible && this.$refs.productAttrCatForm) {
          this.$refs.productAttrCatForm.clearValidate()
        }
      }
    }
  }
</script>
<style rel="stylesheet/scss" lang="scss" scoped>
</style>


