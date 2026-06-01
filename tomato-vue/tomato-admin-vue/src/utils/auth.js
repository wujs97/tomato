import Cookies from 'js-cookie'

const TokenKey = 'loginToken'

export function getToken() {
  return localStorage.getItem("token")
}

export function setToken(token) {
  return Cookies.set(TokenKey, token)
}

export function removeToken() {
  return Cookies.remove(TokenKey)
}
