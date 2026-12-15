# 收款码（可选）

默认的免费版用不到这个目录。

如果你设置了 `BILLING_ENABLED=true` 自己收费运营，可以在首次启动前把收款码图片放在这里，系统会自动导入：

- `wechat-pay.jpg`：微信收款码
- `tng-duitnow.jpg`：Touch 'n Go / DuitNow 收款码

也可以启动后在「平台后台 → 价格与收款」上传。收款码含有个人信息，`.gitignore` 已忽略这里的图片，请不要提交到公开仓库。
