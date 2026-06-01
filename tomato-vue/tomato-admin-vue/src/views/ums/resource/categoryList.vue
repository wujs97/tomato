<template>
  <div>
    <v-search :rule="rule" :span="12" display-mode="mode2" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>

    <el-table
      :data="tableData"
      style="width: 100%;margin-bottom: 20px;"
      row-key="id"
      align="center"
      stripe
      :tree-props="{children: 'children', hasChildren: 'hasChildren'}">
      <el-table-column label="序号" width="55" type="index" align="center">

      </el-table-column>
      <el-table-column
        align="center"
        prop="name"
        label="接口分类名称"
        width="180">
      </el-table-column>
      <el-table-column
        align="center"
        prop="createUserName"
        label="创建人">
      </el-table-column>

      <el-table-column label="创建时间" width="160" align="center">
        <template slot-scope="scope">{{scope.row.createTime | formatDateTime}}</template>
      </el-table-column>

      <el-table-column
        align="center"
        prop="lastModifyUserName"
        label="最后修改人">
      </el-table-column>

      <el-table-column label="最后修改时间" width="160" align="center">
        <template slot-scope="scope">{{scope.row.lastModifyTime | formatDateTime}}</template>
      </el-table-column>




      <el-table-column
        align="center"
        prop="icon"
        label="操作">

        <template slot-scope="scope">
          <el-button type="text" @click="editHandle(scope.row.id)">编辑</el-button>
          <el-divider direction="vertical"></el-divider>

          <template>
            <el-popconfirm title="这是一段内容确定删除吗？" @confirm="delHandle(scope.row.id)">
              <el-button type="text" slot="reference">删除</el-button>
            </el-popconfirm>
          </template>

        </template>
      </el-table-column>

    </el-table>

    <!--新增对话框-->
    <el-dialog
      title="提示"
      :visible.sync="dialogVisible"
      width="600px"
      :before-close="handleClose">

      <el-form :model="editForm" :rules="editFormRules" ref="editForm" label-width="100px" class="demo-editForm">

        <el-form-item label="所属分类" prop="parentId">
          <div class="block">
            <el-cascader
              style="width:460px"
              :options="options"
              :props="{ checkStrictly: true }"
              clearable
              placeholder="试试搜索：模块"
              v-model="editForm.parentId"
              filterable
            >
            </el-cascader>
          </div>
        </el-form-item>

        <el-form-item label="分类名称" prop="name" label-width="100px">
          <el-input v-model="editForm.name" autocomplete="off"></el-input>
        </el-form-item>


        <el-form-item>
          <el-button type="primary" @click="submitForm('editForm')">立即创建</el-button>
          <el-button @click="resetForm('editForm')">重置</el-button>
        </el-form-item>
      </el-form>

    </el-dialog>


  </div>

</template>

<script>
  import Pagination from '@/components/Pagination'
  import {formatDate} from '@/utils/date';

  export default {
    components: {Pagination},
    name: "resourceCategory",
    data() {
      return {
        dialogVisible: false,
        editForm: {
          id: '',
          name: '',
          parentId: []
        },
        listQuery: {
          page: 1,
          limit: 10,
          data: {
            type: 'show_max_no'
          },
          queryRequest: {}
        },
        list: null,
        total: null,
        rule: [

          {
            type: "input",
            field: "name",
            title: "分类名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入分类名称',
            },
            col: {
              span: 9
            }
          },
          {
            type: "DatePicker",
            field: "create_time",
            title: "创建时间",
            value: [],
            props: {
              type: "datetimerange",
              format: "yyyy-MM-dd HH:mm:ss",
              placeholder: "请选择开始时间",
              style: "width:100%"
            },
            col: {
              span: 15
            }
          },
        ],

        editFormRules: {
          parentId: [
            {required: true, message: '请选择所属分类', trigger: 'blur'}
          ],
          name: [
            {required: true, message: '请输入名称', trigger: 'blur'}
          ],
        },
        customButtonOptions: [
          {
            label: "添加分类",
            icon: "el-icon-plus",
            type: "success"
          },
        ],
        tableData: [],
        options: [],
      }
    },
    created() {
      this.getCategory()
      this.listInfo()
    },
    filters: {
      formatDateTime(time) {
        if (time == null || time === '') {
          return '';
        }
        let date = new Date(time);
        return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
      }
    },
    methods: {
      listInfo() {
        this.$api.admin_resource.categoryListInfo(this.listQuery).then(res => {
          this.tableData = res
        })
      },
      getCategory() {
        this.$api.admin_resource.categoryList(this.listQuery).then(res => {
          this.options = res
        })
      },
      onCustomButtonClick(index) {
        if (index === 0) {
          this.getCategory()
          this.dialogVisible = true
        }
      },
      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listQuery.data.type = 'show_max_no'
        this.listInfo()

      },
      submitForm(formName) {
        this.$refs[formName].validate((valid) => {
          if (valid) {
            if (typeof this.editForm.parentId !== 'number') {
              this.editForm.parentId = this.editForm.parentId.slice(-1)[0]
            }
            this.$api.admin_resource.saveOrUpdate({
              "name": this.editForm.name,
              "parentId": this.editForm.parentId,
              "id": this.editForm.id
            }).then(res => {
              this.$message.success(res)
              this.dialogVisible = false
              this.listInfo()
            })
          } else {
            console.log('error submit!!');
            return false;
          }
        });
      },
      editHandle(id) {
        this.$api.admin_resource.categoryOne({"id": id}).then(res => {
          this.editForm = res
          this.dialogVisible = true
        })
      },
      resetForm(formName) {
        this.$refs[formName].resetFields();
        this.dialogVisible = false
        this.editForm = {}
      },
      handleClose() {
        this.resetForm('editForm')
      },
      delHandle(id) {
        this.$api.admin_resource.deleteCategory({"id": id}).then(res => {
          this.$message.success(res)
          this.listInfo()
        })
      }
    }
  }
</script>

<style scoped>

</style>
