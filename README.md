# KeyPass（汉化版）

![](https://img.shields.io/github/v/release/yogeshpaliyal/KeyPass?style=for-the-badge)
[![](https://img.shields.io/f-droid/v/com.yogeshpaliyal.keypass?style=for-the-badge)](https://f-droid.org/en/packages/com.yogeshpaliyal.keypass)
[![](https://img.shields.io/badge/Part%20of-DevLibrary-9cf?color=4285F4&logoColor=4285F4&logo=google&style=for-the-badge)](https://devlibrary.withgoogle.com/products/android/repos/yogeshpaliyal-KeyPass)
[![](https://dcbadge.limes.pink/api/server/https://discord.com/invite/vfcrdVqwee)](https://discord.gg/vfcrdVqwee)

![](cover.png)

> 现代化的密码管理器：凭据不存放在任何服务器上，密码完全掌握在你自己手中，无需担心泄露。

> 免责声明：升级到新版本前，请先做好备份。

<a href="./README_en.md">English</a> 👈

## 功能特性
- [x] 完全离线：未添加任何联网权限
- [x] 开源：代码对所有人可见
- [x] 加密备份与恢复
- [x] 支持深色模式
- [x] Material Design 3 设计
- [x] 阻止屏幕截图
- [x] 使用设备凭据验证（PIN、图案、生物识别）
- [x] 自动备份
- [x] TOTP 动态口令
- [x] Jetpack Compose 构建
- [x] 自动填充服务

#### 支持导入
- [x] Google Chrome CSV
- [x] KeePass CSV
- [ ] BitWarden

#### 支持导出
- [ ] Google Chrome
- [ ] KeePass
- [ ] BitWarden

## 🛠️ 语言、工具与框架
1. Kotlin
2. Cipher（用于备份加密与解密）
3. Material Design 3
4. MVI 架构
5. LiveData 与 MutableLiveData
6. Room 数据库
7. Hilt（依赖注入）
8. Jetpack Data Store Preference

## 🧰 环境要求

| 工具 | 版本 |
|------|------|
| Android Studio | Ladybug Feature Drop 2024.2.2 |
| Java | 17 |

## ✍️ 原作者

👤 **Yogesh Choudhary Paliyal**

* Twitter: [@yogeshpaliyal](https://twitter.com/yogeshpaliyal)
* Email: yogeshpaliyal.foss@gmail.com

## 🤝 参与贡献

1. 先提交 Issue 讨论你想要修改的内容
2. Fork 本项目
3. 创建功能分支（`git checkout -b feature/amazing-feature`）
4. 提交更改（`git commit -m 'Add some amazing feature'`）
5. 推送分支（`git push origin feature/amazing-feature`）
6. 发起 Pull Request

## 下载链接

- [Google Play](https://play.google.com/store/apps/details?id=com.yogeshpaliyal.keypass)
- [F-Droid](https://f-droid.org/en/packages/com.yogeshpaliyal.keypass/)

## 📝 许可证

```
MIT License

Copyright (c) 2021 Yogesh Choudhary Paliyal

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
