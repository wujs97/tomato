<template>
  <div class="login">
    <div v-if="loginForm.type=='account'">
      <el-form :model="loginForm" :rules="rules" ref="loginForm" label-width="80px">
        <el-form-item label="用户名" prop="username" style="width: 380px;">
          <el-input v-model="loginForm.username"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password" style="width: 380px;">
          <el-input v-model="loginForm.password" type="password"></el-input>
        </el-form-item>

      </el-form>
      <div style="display: inline;margin-top: 5px">
        <el-button style="margin-left: 80px;margin-top: 20px" type="primary" @click="submitForm('loginForm')">确认登录
        </el-button>
        <el-button type="primary" @click="loginType('phone')">手机验证码登录</el-button>
      </div>
    </div>
    <div v-if="loginForm.type=='phone'">
      <span style="color: red;text-align: center;margin-left: 100px;">未注册的手机号会自动注册账号!</span>
      <div style="height: 20px"></div>
      <el-form :model="loginForm" :rules="rule_code" ref="loginForm" label-width="80px">
        <el-form-item label="手机号" prop="phone" style="width: 380px;">
          <el-input v-model="loginForm.phone"></el-input>
        </el-form-item>

        <el-form-item label="验证码" prop="code" style="width: 380px;display: inline">
          <el-input v-model="loginForm.code" style="width: 172px; float: left" maxlength="6"></el-input>
          <el-button class="captchaImg" :disabled="!canClick" @click="sendCode"> {{getCode}}</el-button>
        </el-form-item>

      </el-form>
      <div style="display: inline;margin-top: 5px">
        <el-button style="margin-left: 80px;margin-top: 20px" type="primary" @click="submitForm('loginForm')">确认登录
        </el-button>
        <el-button type="primary" @click="loginType('account')">账号密码登录</el-button>
      </div>
    </div>
  </div>
</template>

<script>

  import qs from 'qs'
  import {setSupport, getSupport, setCookie, getCookie} from '@/utils/support';

  export default {
    name: "Login",
    data() {
      return {
        loginForm: {
          grant_type: 'password',
          client_id: 'client-app',
          client_secret: '123456',
          username: 'normal',
          password: '888888',
          phone: '',
          type: 'phone',
          code: ''
        },
        getCode: '获取验证码',
        canClick: true, // 验证码是否禁用
        totalTime: 60,
        rules: {
          username: [
            {required: true, message: '请输入用户名', trigger: 'blur'}
          ],
          password: [
            {required: true, message: '请输入密码', trigger: 'blur'}
          ],
        },
        rule_code: {
          phone: [
            { required: true, message: '手机号不能为空' },
            { type: 'number',
              message: '手机号格式不正确',
              trigger: 'blur',
              transform (value) {
                var phonereg = 11 && /^((13|14|15|16|17|18|19)[0-9]{1}\d{8})$/
                if (!phonereg.test(value)) {
                  return false
                }else{
                  return Number(value)
                }
              }
            }
          ],
          code: [
            {required: true, message: '请输入验证码', trigger: 'blur'},
            {min: 6, max: 6,  message: '长度为 6 个字符', trigger: 'blur'}
          ],
        },
        captchaImg: null
      };
    },
    methods: {
      submitForm(formName) {
        this.$refs[formName].validate((valid) => {
          if (valid) {
            this.$api.login.login(qs.stringify(this.loginForm)).then(res => {
              this.$message.success("登录成功");
              this.$router.push({path: '/'})
            })
          } else {
            console.log('error submit!!');
            return false;
          }
        });
      },
      resetForm(formName) {
        this.$refs[formName].resetFields();
      },
      loginType(type) {
        this.loginForm.type = type
      },
      sendCode() {
        let phone = this.loginForm.phone;
        if (undefined === phone || phone === '') {
          this.$message.warning("请输入手机号");
          return
        }
        var phonereg = 11 && /^((13|14|15|16|17|18|19)[0-9]{1}\d{8})$/
        if (!phonereg.test(phone)) {
          this.$message.warning("请输入正确的手机号码");
          return
        }
        this.verificationCode()
        this.$api.aliyun_meassge.send({"phone":this.loginForm.phone}).then(res=>{
          this.$message.success(res)
        })

      },
      verificationCode() {
        if (!this.canClick) return
        this.canClick = false
        this.getCode = this.totalTime + 's后重新发送'
        let clock = window.setInterval(() => {
          this.totalTime--
          this.getCode = this.totalTime + 's后重新发送'
          if (this.totalTime < 0) {
            window.clearInterval(clock)
            this.getCode = '重新发送验证码'
            this.totalTime = 60
            this.canClick = true
          }
        }, 1000)
      },
    },


  }
</script>

<style scoped>

  .el-row {
    background-color: #fafafa;
    height: 100%;
    display: flex;
    align-items: center;
    text-align: center;
    justify-content: center;
  }

  .login {
    width: 500px;
    height: 350px;
    position: absolute;
    left: 50%;
    top: 50%;
    transform: translate(-50%, -50%);
  }

  .el-divider {
    height: 200px;
  }

  .captchaImg {
    float: left;
    margin-left: 8px;
    border-radius: 4px;
  }

</style>
