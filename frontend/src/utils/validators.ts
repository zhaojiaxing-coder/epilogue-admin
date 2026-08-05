import type { FormItemRule } from 'element-plus'

/**
 * 通用表单校验规则，适配 Element Plus Form Rules
 */

/** 必填校验 */
export function requiredRule(message: string, trigger: string = 'blur'): FormItemRule {
  return { required: true, message, trigger }
}

/** 用户名校验：字母/数字/下划线，3-20位 */
export function usernameRule(trigger: string = 'blur'): FormItemRule {
  return {
    pattern: /^[a-zA-Z0-9_]{3,20}$/,
    message: '用户名只能包含字母、数字、下划线，长度3-20位',
    trigger
  }
}

/** 密码校验：6-20位，至少包含字母和数字 */
export function passwordRule(trigger: string = 'blur'): FormItemRule {
  return {
    pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*?&]{6,20}$/,
    message: '密码需6-20位，且包含字母和数字',
    trigger
  }
}

/** 手机号校验 */
export function phoneRule(trigger: string = 'blur'): FormItemRule {
  return {
    pattern: /^1[3-9]\d{9}$/,
    message: '请输入正确的手机号',
    trigger
  }
}

/** 邮箱校验 */
export function emailRule(trigger: string = 'blur'): FormItemRule {
  return {
    pattern: /^[\w.-]+@[\w.-]+\.\w+$/,
    message: '请输入正确的邮箱地址',
    trigger
  }
}

/** 生成确认密码校验（需传入 passwordRef） */
export function confirmPasswordRule(
  passwordRef: () => string | undefined,
  trigger: string = 'blur'
): FormItemRule {
  return {
    validator: (_rule: unknown, value: string, callback: (error?: Error) => void) => {
      if (!value) {
        callback(new Error('请再次输入密码'))
      } else if (value !== passwordRef()) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    },
    trigger
  }
}
