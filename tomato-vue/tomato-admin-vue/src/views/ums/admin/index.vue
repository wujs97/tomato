<template> 
  <div class="app-container">
    <v-search :rule="rule" :span="24" display-mode="mode1" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>

    <div class="table-container">

      <div class="table-container">
        <el-table ref="adminTable"
                  :data="list"
                  style="width: 100%;"
                  border
                  v-loading="listLoading">
          <el-table-column label="序号" :show-overflow-tooltip="true" type="index" width="100" align="center">
          </el-table-column>
          <el-table-column label="帐号" :show-overflow-tooltip="true" align="center" width="150">
            <template slot-scope="scope">{{scope.row.name}}</template>
          </el-table-column>
          <el-table-column label="角色" :show-overflow-tooltip="true" align="center" width="150">
            <template slot-scope="scope">{{scope.row.roleName}}</template>
          </el-table-column>
          <el-table-column label="姓名" :show-overflow-tooltip="true" align="center" width="100">
            <template slot-scope="scope">{{scope.row.realName}}</template>
          </el-table-column>
          <el-table-column label="手机号码" :show-overflow-tooltip="true" align="center" width="150">
            <template slot-scope="scope">{{scope.row.phone}}</template>
          </el-table-column>
          <el-table-column label="邮箱" :show-overflow-tooltip="true" align="center" width="160">
            <template slot-scope="scope">{{scope.row.email}}</template>
          </el-table-column>
          <el-table-column label="创建人员" :show-overflow-tooltip="true" width="100" align="center">
            <template slot-scope="scope">{{scope.row.createUserName}}</template>
          </el-table-column>
          <el-table-column label="创建时间" :show-overflow-tooltip="true" width="155" align="center">
            <template slot-scope="scope">{{scope.row.createTime | formatDateTime}}</template>
          </el-table-column>
          <el-table-column label="修改人员" :show-overflow-tooltip="true" width="100" align="center">
            <template slot-scope="scope">{{scope.row.lastModifyUserName}}</template>
          </el-table-column>
          <el-table-column label="修改时间" :show-overflow-tooltip="true" width="155" align="center">
            <template slot-scope="scope">{{scope.row.lastModifyTime | formatDateTime}}</template>
          </el-table-column>
          <!--<el-table-column label="最后登录" width="160" align="center">
            <template slot-scope="scope">{{scope.row.loginTime | formatDateTime}}</template>
          </el-table-column>-->
          <el-table-column label="是否启用" width="100" align="center">
            <template slot-scope="scope">
              <el-switch
                @change="handleStatusChange(scope.$index, scope.row)"
                :active-value="0"
                :inactive-value="1"
                v-model="scope.row.status">
              </el-switch>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" align="center">
            <template slot-scope="scope">
              <el-button size="mini"
                         type="text"
                         @click="handleSelectRole(scope.$index, scope.row)">分配角色
              </el-button>
              <el-button size="mini"
                         type="text"
                         @click="handleUpdate(scope.$index, scope.row)">
                编辑
              </el-button>
              <el-button size="mini"
                         type="text"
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

      <el-dialog
        :title="isEdit?'编辑用户':'添加用户'"
        :visible.sync="dialogVisible"
        width="40%">
        <el-form :model="admin"
                 ref="adminForm"
                 :rules="userFormRules"
                 label-width="150px" size="small">
          <el-form-item label="用户帐号：" prop="name">
            <el-input v-model="admin.name" style="width: 250px"></el-input>
          </el-form-item>
          <el-form-item label="用户姓名：" prop="realName">
            <el-input v-model="admin.realName" style="width: 250px"></el-input>
          </el-form-item>
          <el-form-item label="手机号码：" prop="phone">
            <el-input v-model="admin.phone" style="width: 250px"></el-input>
          </el-form-item>
          <el-form-item label="邮箱地址：" prop="email">
            <el-input v-model="admin.email" style="width: 250px"></el-input>
          </el-form-item>
          <el-form-item label="重置密码：" v-if="isEdit">
            <el-radio-group v-model="admin.initPasswd">
              <el-radio :label="0">是</el-radio>
              <el-radio :label="1">否</el-radio>
            </el-radio-group>
          </el-form-item>

          <!-- <el-form-item label="密码：">
             <el-input v-model="admin.passwd" type="passwd" style="width: 250px"></el-input>
           </el-form-item>-->
          <el-form-item label="用户备注：">
            <el-input v-model="admin.remark"
                      type="textarea"
                      :rows="5"
                      style="width: 250px"></el-input>
          </el-form-item>
          <el-form-item label="是否启用：">
            <el-radio-group v-model="admin.status">
              <el-radio :label="0">是</el-radio>
              <el-radio :label="1">否</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <div slot="footer" class="dialog-footer" align="center" style="align-items: center">
          <el-button @click="dialogVisible = false" size="small">取 消</el-button>
          <el-button type="primary" @click="handleDialogConfirm('adminForm')" size="small">确 定</el-button>
        </div>
      </el-dialog>
      <el-dialog
        title="分配角色"
        :visible.sync="allocDialogVisible"
        width="30%">
        <el-select v-model="allocRoleIds" multiple placeholder="请选择" size="small" style="width: 80%">
          <el-option
            v-for="item in allRoleList"
            :key="item.id"
            :label="item.roleName"
            :value="item.id">
          </el-option>
        </el-select>
        <span slot="footer" class="dialog-footer">
        <el-button @click="allocDialogVisible = false" size="small">取 消</el-button>
        <el-button type="primary" @click="handleAllocDialogConfirm()" size="small">确 定</el-button>
      </span>
      </el-dialog>
    </div>
  </div>
</template>
<script>
  import {fetchList, createAdmin, updateAdmin, updateStatus, deleteAdmin, getRoleByAdmin, allocRole} from '@/api/login';
  import {formatDate} from '@/utils/date';
  import Pagination from '@/components/Pagination'

  const defaultAdmin = {
    id: null,
    name: null,
    passwd: null,
    realName: null,
    email: null,
    remark: null,
    status: 0,
    initPasswd: 1,
  };
  export default {
    name: 'adminList',
    components: {Pagination},
    data() {
      return {
        dictOptions: [],
        listQuery: {
          page: 1,
          limit: 10,
          data: {},
          queryRequest: {}
        },

        list: null,
        total: 0,
        listLoading: false,
        dialogVisible: false,
        admin: Object.assign({}, defaultAdmin),
        isEdit: false,
        allocDialogVisible: false,
        allocRoleIds: [],
        allRoleList: [],
        allocAdminId: null,
        customButtonOptions: [
          {
            label: "添加用户",
            icon: "el-icon-plus",
            type: "success"
          },
        ],
        userFormRules: {
          name: [
            {required: true, message: '请输入账号', trigger: 'blur'}
          ],
          realName: [
            {required: true, message: '请输入姓名', trigger: 'blur'}
          ],
          status: [
            {required: true, message: '请选择是否启用', trigger: 'blur'}
          ],
          phone: [
            {required: true, message: '请输入电话号码', trigger: 'blur'}
          ],
          email: [
            {required: true, message: '请输入邮箱地址', trigger: 'blur'}
          ],
        },
        rule: [
          {
            type: "select",
            field: "t.status",
            title: "用户状态",
            options: [
              {value: '', label: '全部'}, {value: '0', label: '启用'}, {value: '1', label: '禁用'},
            ],
            props: {
              multiple: false,
              style: "width:100%"
            },
            col: {
              span: 6
            }
          },
          {
            type: "select",
            field: "t2.id",
            title: "用户角色",
            options: [],
            props: {
              multiple: false,
              style: "width:100%"
            },
            col: {
              span: 6
            }
          },
          {
            type: "input",
            field: "t.name",
            title: "用户账号",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入用户账号',
            },
            col: {
              span: 6
            }
          },
          {
            type: "input",
            field: "t.real_name",
            title: "真实姓名",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入用户名称',
            },
            col: {
              span: 6
            }
          },
          {
            type: "input",
            field: "t.phone",
            title: "手机号码",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入手机号',
            },
            col: {
              span: 6
            }
          }, {
            type: "input",
            field: "t.email",
            title: "邮箱地址",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入邮箱',
            },
            col: {
              span: 6
            }
          },

          {
            type: "DatePicker",
            field: "t.create_time",
            title: "创建时间",
            value: [],
            props: {
              type: "datetimerange",
              format: "yyyy-MM-dd HH:mm:ss",
              placeholder: "请选择开始时间",
              style: "width:100%"
            },
            col: {
              span: 8
            }
          },
        ],

      }
    },
    created() {
      this.listInfo();
      this.getAllRoleList();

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
      handleResetSearch() {
        this.listQuery = Object.assign({}, defaultListQuery);
      },
      handleSearchList() {
        this.listQuery.pageNum = 1;
        this.listInfo();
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
      handleAdd() {
        this.dialogVisible = true;
        this.isEdit = false;
        this.admin = Object.assign({}, defaultAdmin);
      },
      handleStatusChange(index, row) {
        this.$confirm('是否要修改该状态?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.admin_user.save({"id": row.id, "status": row.status, "type": "updateStatus"}).then(response => {
            this.$message({
              type: 'success',
              message: '修改成功!'
            });
            this.listInfo()
          });
        }).catch(() => {
          this.$message({
            type: 'info',
            message: '取消修改'
          });
          this.listInfo();
        });
      },
      handleDelete(index, row) {
        this.$confirm('是否要删除该用户?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.admin_user.deleteUser({"id": row.id}).then(response => {
            this.$message({
              type: 'success',
              message: '删除成功!'
            });
            this.listInfo();
          });
        });
      },
      handleUpdate(index, row) {
        this.dialogVisible = true;
        this.isEdit = true;
        this.admin = Object.assign({}, row);
      },

      handleDialogConfirm(formName) {
        this.$refs[formName].validate((valid) => {
          if (valid) {
            this.$confirm('是否要确认?', '提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              this.$api.admin_user.save(this.admin).then(response => {
                this.$message({
                  message: '修改成功！',
                  type: 'success'
                });
                this.dialogVisible = false;
                this.listInfo();
              })
            })
          } else {
            console.log('error submit!!');
            return false;
          }
        })
      },
      handleAllocDialogConfirm() {
        this.$confirm('是否要确认?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          let params = new URLSearchParams();

          this.$api.admin_user.saveUserRole({"id": this.allocAdminId, "roleIds": this.allocRoleIds}).then(response => {
            this.$message({
              message: '分配成功！',
              type: 'success'
            });
            this.allocDialogVisible = false;
            this.listInfo()

          })
        })
      },
      handleSelectRole(index, row) {
        this.allocAdminId = row.id;
        this.allocDialogVisible = true;
        this.getRoleListByAdmin(row.id);
      },
      onCustomButtonClick(index) {
        if (index === 0) {
          this.handleAdd()
        }
      },
      listInfo() {
        this.listLoading = true;
        this.$api.admin_user.listInfo(this.listQuery).then(response => {
          this.listLoading = false;
          this.list = response.list;
          this.total = response.total;
        });
      },
      getAllRoleList() {
        this.$api.admin_role.listAll().then(response => {
          this.allRoleList = response;
          //根据角色查询初始化
          for (var i = 0; i < this.allRoleList.length; i++) {
            this.dictOptions.push({
              label: this.allRoleList[i].roleName,
              value: this.allRoleList[i].id
            })
          }
          this.rule[1].options = this.dictOptions
        });
      },
      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listInfo()

      },
      getRoleListByAdmin(adminId) {
        this.$api.admin_user.getRoleByUserId({"id": adminId}).then(response => {
          this.allocRoleIds = response;
        });
      }
    }
  }
</script>
<style></style>


