-- SmallBiz Manager · V21：免费开源版
-- 收费功能默认关闭（BILLING_ENABLED=false），全部功能开放。

-- 还没有上传收款码的收款方式：清掉内置的收款人，由部署者自己填写
UPDATE payment_methods SET payee_name = NULL WHERE qr_image_path IS NULL;

-- 功能说明里不再提会员限制（介绍会员和激活码的「套餐」类话术保留，只在启用收费时显示）
UPDATE support_faqs SET answer = REPLACE(REPLACE(answer, '高级会员可以在', '可以在'), '导出是高级会员功能。', '')
WHERE question = '可以导出 Excel 吗？';
UPDATE support_faqs SET answer = REPLACE(REPLACE(answer, '普通会员最多新建 3 个商品（删除不返还次数），高级永久会员不限。', ''), '（需要高级会员）', '')
WHERE question = '怎么批量导入商品？';
UPDATE support_faqs SET answer = REPLACE(answer, '普通会员最多开 2 家店（关闭店铺不返还次数），高级永久会员不限（合理使用，每个账号最多 5 家）。', '')
WHERE question = '可以开多个店铺吗？';
UPDATE support_faqs SET answer = REPLACE(answer, '可以，员工账号是高级会员功能，每家店店主以外最多 5 人。', '可以。')
WHERE question = '可以让员工一起用吗？';
UPDATE support_faqs SET answer = REPLACE(answer, '打印标签是高级会员功能。', '')
WHERE question = '没有条码的商品怎么办？能打印条码标签吗？';
UPDATE support_faqs SET answer = REPLACE(answer, '高级会员可以启用多仓库（最多 5 个）：', '可以启用多仓库：')
WHERE question = '有多个仓库或门店怎么管理库存？';
UPDATE support_faqs SET answer = REPLACE(answer, '可以，客户协议价是高级会员功能。', '可以。')
WHERE question = '可以给老客户设置专门的价格吗？';
UPDATE support_faqs SET answer = REPLACE(answer, '赊账是高级会员功能。', '')
WHERE question = '客户赊账怎么记？';
UPDATE support_faqs SET answer = REPLACE(answer, '对账单是高级会员功能。', '')
WHERE question = '怎么给客户出对账单？';
UPDATE support_faqs SET answer = REPLACE(answer, '供应商管理是高级会员功能，也可以用 Excel 批量导入。', '也可以用 Excel 批量导入。')
WHERE question = '怎么管理供应商？';

-- 「开源」类话术只在没有启用收费时显示
INSERT INTO support_faqs (category, question, keywords, answer, action_label, action_path, is_quick_reply, sort_order, updated_at) VALUES
('开源', '这个系统收费吗？', '收费,价格,多少钱,免费,会员,激活码,费用,付费,升级,开源,套餐',
 '不收费。SmallBiz Manager 是免费开源软件，全部功能都可以直接使用，没有会员等级，也不需要激活码。',
 NULL, NULL, TRUE, 3, UTC_TIMESTAMP(6));
