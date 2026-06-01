module.exports = {

    // 配置跨域请求
    devServer: {
        port:8081 ,
        host: 'localhost',
        open: true,
        https: false,
        proxy: {
            '/api': {
                target: 'http://1.14.43.230:8080/',
                ws: true,
                changeOrigin: true,
                pathRewrite: {
                    '^/api': ''
                }
            }
        }

    }

}
