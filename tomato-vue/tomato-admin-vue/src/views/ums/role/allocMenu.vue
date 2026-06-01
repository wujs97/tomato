<template>
  <el-card class="form-container" shadow="never">
    <div style="margin-top: 20px" align="center">
      <el-tree
        :data="menuTreeList"
        show-checkbox
        default-expand-all
        node-key="id"
        ref="tree"
        highlight-current
        :props="defaultProps">
      </el-tree>

      <el-button type="primary" @click="handleSave()">保存</el-button>
      <el-button @click="handleClear()">清空</el-button>
      <el-button @click="black()">返回</el-button>
    </div>

  </el-card>
</template>

<script>
  import {fetchTreeList} from '@/api/menu';
  import {listMenuByRole, allocMenu} from '@/api/role';

  export default {
    name: "allocMenu",
    data() {
      return {
        menuTreeList: [],
        defaultProps: {
          children: 'children',
          label: 'title'
        },
        roleId: null
      };
    },
    created() {
      this.roleId = this.$route.query.roleId;
      this.treeList();
      this.getRoleMenu(this.roleId);
    },
    methods: {
      treeList() {
        this.$api.admin_menu.treeList().then(res => {
          this.menuTreeList = res;
        })
      },
      getRoleMenu(roleId) {
        this.$api.admin_menu.getRoleMenu({"role_id": roleId}).then(res => {
          let menuList = res;
          let checkedMenuIds = [];
          if (menuList != null && menuList.length > 0) {
            for (let i = 0; i < menuList.length; i++) {
              let menu = menuList[i];
              if (menu.parentId !== 0) {
                checkedMenuIds.push(menu.id);
              }
            }
          }

          this.$refs.tree.setCheckedKeys(checkedMenuIds);
        })

      },
      black() {
        this.$router.back();
      },
      handleSave() {
        let checkedNodes = this.$refs.tree.getCheckedNodes();
        let checkedMenuIds = new Set();
        if (checkedNodes != null && checkedNodes.length > 0) {
          for (let i = 0; i < checkedNodes.length; i++) {
            let checkedNode = checkedNodes[i];
            checkedMenuIds.add(checkedNode.id);
            if (checkedNode.parentId !== 0) {
              checkedMenuIds.add(checkedNode.parentId);
            }
          }
        }

        this.$confirm('是否分配菜单？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {

          this.$api.admin_role.saveRoleMenu({
            "roleId": this.roleId,
            "menuIds": Array.from(checkedMenuIds)
          }).then(response => {
            this.$message({
              message: '分配成功',
              type: 'success',
              duration: 1000
            });
            this.$router.back();
          })
        })
      },
      handleClear() {
        this.$refs.tree.setCheckedKeys([]);
      }
    }
  }
</script>

<style scoped>

</style>
