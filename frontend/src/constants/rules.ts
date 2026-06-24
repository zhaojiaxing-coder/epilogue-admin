import { requiredRule, usernameRule, passwordRule, phoneRule, emailRule, confirmPasswordRule } from '@/utils/validators'
import type { FormItemRule } from 'element-plus'

/**
 * 常用表单校验规则组合，直接用于 Element Plus Form Rules
 */

/** 登录表单规则 */
export function loginRules(): Record<string, FormItemRule[]> {
  return {
    username: [requiredRule('请输入用户名'), usernameRule()],
    password: [requiredRule('请输入密码'), { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }]
  }
}

/** 用户信息编辑规则 */
export function userInfoRules(): Record<string, FormItemRule[]> {
  return {
    nickname: [requiredRule('请输入昵称')],
    email: [emailRule()],
    phone: [phoneRule()]
  }
}

/** 用户管理表单规则 */
export function userManageRules(): Record<string, FormItemRule[]> {
  return {
    username: [requiredRule('请输入用户名'), usernameRule()],
    nickname: [requiredRule('请输入昵称')],
    password: [requiredRule('请输入密码'), passwordRule()],
    email: [emailRule()],
    phone: [phoneRule()]
  }
}

/** 密码修改规则（需传入新密码 getter） */
export function passwordChangeRules(newPasswordGetter: () => string | undefined): Record<string, FormItemRule[]> {
  return {
    oldPassword: [requiredRule('请输入原密码')],
    newPassword: [requiredRule('请输入新密码'), passwordRule()],
    confirmPassword: [requiredRule('请确认新密码'), confirmPasswordRule(newPasswordGetter)]
  }
}
