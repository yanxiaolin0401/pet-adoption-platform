-- 宠物救助领养平台 - 种子数据脚本
-- 执行方式: mysql -u root -p pet_adoption < data/seed_data.sql

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- ============================================
-- 1. 宠物数据 (pets + pet_images)
-- ============================================

-- 猫咪数据 (15只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('小白', 'CAT', '橘猫', 2, 'MALE', 4.5, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺亲人，喜欢被抚摸，适合家庭饲养', '在小区垃圾桶旁发现，已救助半年，身体健康', '/api/images/pets/cats/cat.0.jpg', 128, NOW(), NOW()),
('花花', 'CAT', '三花猫', 1, 'FEMALE', 3.2, 'HEALTHY', 'AVAILABLE', 1, 1, '活泼好动，喜欢玩耍，对人友善', '流浪猫妈妈生的小猫，已做完驱虫', '/api/images/pets/cats/cat.1.jpg', 95, NOW(), NOW()),
('咪咪', 'CAT', '狸花猫', 3, 'FEMALE', 4.0, 'HEALTHY', 'AVAILABLE', 1, 1, '安静乖巧，喜欢晒太阳，不爱吵闹', '原主人搬家无法带走，性格稳定', '/api/images/pets/cats/cat.2.jpg', 76, NOW(), NOW()),
('小橘', 'CAT', '橘猫', 1, 'MALE', 3.8, 'HEALTHY', 'AVAILABLE', 0, 1, '贪吃可爱，性格开朗，容易相处', '救助站收留的流浪猫，正在找家', '/api/images/pets/cats/cat.3.jpg', 112, NOW(), NOW()),
('雪球', 'CAT', '白猫', 2, 'MALE', 4.2, 'HEALTHY', 'AVAILABLE', 1, 1, '优雅安静，喜欢被抱，颜值很高', '纯白色长毛猫，定期洗澡美容', '/api/images/pets/cats/cat.4.jpg', 203, NOW(), NOW()),
('黑炭', 'CAT', '黑猫', 4, 'MALE', 5.0, 'HEALTHY', 'AVAILABLE', 1, 1, '忠诚护主，独立性强，适合上班族', '黑猫警长同款，聪明机警', '/api/images/pets/cats/cat.5.jpg', 67, NOW(), NOW()),
('布丁', 'CAT', '英短', 2, 'FEMALE', 4.5, 'HEALTHY', 'AVAILABLE', 1, 1, '圆脸可爱，性格温和，喜欢撒娇', '英短蓝猫，圆滚滚很可爱', '/api/images/pets/cats/cat.6.jpg', 156, NOW(), NOW()),
('奶茶', 'CAT', '英短', 1, 'MALE', 3.5, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼好动，喜欢互动，适合有耐心的人', '英短乳白色，小时候很萌', '/api/images/pets/cats/cat.7.jpg', 89, NOW(), NOW()),
('美美', 'CAT', '美短', 3, 'FEMALE', 4.8, 'HEALTHY', 'AVAILABLE', 1, 1, '乖巧听话，喜欢被抚摸，不挑食', '美短虎斑纹，经典花色', '/api/images/pets/cats/cat.8.jpg', 134, NOW(), NOW()),
('虎子', 'CAT', '美短', 2, 'MALE', 5.2, 'HEALTHY', 'AVAILABLE', 1, 1, '精力充沛，喜欢玩耍，适合有大空间', '美短标斑，虎纹清晰', '/api/images/pets/cats/cat.9.jpg', 78, NOW(), NOW()),
('妞妞', 'CAT', '布偶', 1, 'FEMALE', 3.0, 'HEALTHY', 'AVAILABLE', 0, 1, '温柔粘人，喜欢被抱，仙女猫', '布偶猫，蓝眼睛很漂亮', '/api/images/pets/cats/cat.10.jpg', 245, NOW(), NOW()),
('王子', 'CAT', '布偶', 2, 'MALE', 4.0, 'HEALTHY', 'AVAILABLE', 1, 1, '高贵优雅，性格温和，颜值担当', '布偶重点色，像小王子', '/api/images/pets/cats/cat.11.jpg', 189, NOW(), NOW()),
('小黑', 'CAT', '黑白猫', 1, 'MALE', 3.5, 'HEALTHY', 'AVAILABLE', 0, 1, '机灵活泼，喜欢探险，好奇心强', '奶牛猫，黑白分明', '/api/images/pets/cats/cat.12.jpg', 56, NOW(), NOW()),
('点点', 'CAT', '玳瑁猫', 2, 'FEMALE', 3.8, 'HEALTHY', 'AVAILABLE', 1, 1, '安静内敛，需要耐心相处', '玳瑁花色，独一无二', '/api/images/pets/cats/cat.13.jpg', 45, NOW(), NOW()),
('招财', 'CAT', '金吉拉', 3, 'MALE', 5.5, 'HEALTHY', 'AVAILABLE', 1, 1, '优雅高贵，喜欢安静环境', '金吉拉银色，毛发闪亮', '/api/images/pets/cats/cat.14.jpg', 167, NOW(), NOW());

-- 狗狗数据 (15只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('旺财', 'DOG', '金毛', 3, 'MALE', 28.0, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺友善，喜欢户外运动，适合有院子', '原主人出国，已训练基本指令', '/api/images/pets/dogs/dog.0.jpg', 312, NOW(), NOW()),
('大黄', 'DOG', '金毛', 2, 'MALE', 25.0, 'HEALTHY', 'AVAILABLE', 1, 1, '活泼开朗，喜欢游泳，对人友好', '金毛寻回犬，喜欢捡球', '/api/images/pets/dogs/dog.1.jpg', 256, NOW(), NOW()),
('豆豆', 'DOG', '泰迪', 1, 'MALE', 5.0, 'HEALTHY', 'AVAILABLE', 0, 1, '聪明活泼，喜欢撒娇，适合公寓', '泰迪贵宾，棕色卷毛', '/api/images/pets/dogs/dog.2.jpg', 189, NOW(), NOW()),
('球球', 'DOG', '泰迪', 2, 'FEMALE', 4.5, 'HEALTHY', 'AVAILABLE', 1, 1, '乖巧可爱，喜欢被抱，不掉毛', '泰迪红棕色，像小熊', '/api/images/pets/dogs/dog.3.jpg', 167, NOW(), NOW()),
('小白', 'DOG', '比熊', 1, 'MALE', 4.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼可爱，喜欢玩耍，适合家庭', '比熊白色卷毛，像棉花糖', '/api/images/pets/dogs/dog.4.jpg', 145, NOW(), NOW()),
('雪雪', 'DOG', '萨摩耶', 2, 'FEMALE', 18.0, 'HEALTHY', 'AVAILABLE', 1, 1, '微笑天使，性格温和，喜欢雪', '萨摩耶白色，笑容治愈', '/api/images/pets/dogs/dog.5.jpg', 278, NOW(), NOW()),
('哈士奇', 'DOG', '哈士奇', 3, 'MALE', 22.0, 'HEALTHY', 'AVAILABLE', 1, 1, '活泼好动，喜欢拆家，需要大空间', '二哈本哈，表情包担当', '/api/images/pets/dogs/dog.6.jpg', 423, NOW(), NOW()),
('柯基', 'DOG', '柯基', 2, 'MALE', 12.0, 'HEALTHY', 'AVAILABLE', 1, 1, '短腿可爱，屁股很翘，喜欢跑', '柯基彭布罗克，小短腿', '/api/images/pets/dogs/dog.7.jpg', 356, NOW(), NOW()),
('小短腿', 'DOG', '柯基', 1, 'FEMALE', 10.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼机灵，喜欢追球，蜜桃臀', '柯基黄白色，腿很短', '/api/images/pets/dogs/dog.8.jpg', 234, NOW(), NOW()),
('拉拉', 'DOG', '拉布拉多', 4, 'MALE', 30.0, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺聪明，喜欢游泳，导盲犬品种', '拉布拉多黄色，很听话', '/api/images/pets/dogs/dog.9.jpg', 198, NOW(), NOW()),
('黑豆', 'DOG', '拉布拉多', 2, 'MALE', 28.0, 'HEALTHY', 'AVAILABLE', 1, 1, '忠诚护主，喜欢运动，适合跑步', '拉布拉多黑色，很壮实', '/api/images/pets/dogs/dog.10.jpg', 156, NOW(), NOW()),
('边边', 'DOG', '边境牧羊犬', 3, 'MALE', 20.0, 'HEALTHY', 'AVAILABLE', 1, 1, '最聪明的狗，喜欢放羊，需要任务', '边牧黑白，眼神犀利', '/api/images/pets/dogs/dog.11.jpg', 267, NOW(), NOW()),
('德德', 'DOG', '德牧', 4, 'MALE', 35.0, 'HEALTHY', 'AVAILABLE', 1, 1, '忠诚勇敢，适合看家，需要训练', '德牧黑背，警犬气质', '/api/images/pets/dogs/dog.12.jpg', 189, NOW(), NOW()),
('法法', 'DOG', '法斗', 2, 'MALE', 10.0, 'HEALTHY', 'AVAILABLE', 1, 1, '丑萌可爱，喜欢打呼噜，适合公寓', '法斗虎斑色，表情丰富', '/api/images/pets/dogs/dog.13.jpg', 312, NOW(), NOW()),
('牛牛', 'DOG', '法斗', 1, 'FEMALE', 8.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼可爱，喜欢撒娇，怕热', '法斗奶油色，很萌', '/api/images/pets/dogs/dog.14.jpg', 245, NOW(), NOW());

-- ============================================
-- 2. 轮播图数据 (carousels)
-- ============================================

INSERT INTO carousels (title, image_url, link_url, sort_order, status, created_at, updated_at) VALUES
('欢迎来到宠物领养平台', '/api/images/carousels/banner1.jpg', '/pets', 1, 'ACTIVE', NOW(), NOW()),
('给流浪动物一个温暖的家', '/api/images/carousels/banner2.jpg', '/pets', 2, 'ACTIVE', NOW(), NOW()),
('领养代替购买，用爱终止流浪', '/api/images/carousels/banner3.jpg', '/articles', 3, 'ACTIVE', NOW(), NOW()),
('加入我们，成为志愿者', '/api/images/carousels/banner4.jpg', '/articles', 4, 'ACTIVE', NOW(), NOW());

-- ============================================
-- 3. 资讯文章数据 (articles)
-- ============================================

INSERT INTO articles (title, author_id, cover_image_url, summary, content, article_type, status, view_count, created_at, updated_at) VALUES
('春季养宠指南：如何帮助宠物度过换毛期', 1, '/api/images/articles/spring.jpg', '春季是宠物换毛的高峰期，本文将介绍如何帮助宠物顺利度过换毛期，保持毛发健康亮泽。', '<p>春季是宠物换毛的高峰期，很多铲屎官都会发现家里到处都是宠物的毛发。</p><p>本文将为大家介绍几个实用技巧：</p><ul><li>定期梳理毛发，每天至少一次</li><li>补充优质蛋白质和Omega-3</li><li>保持室内湿度适宜</li><li>适当增加洗澡频率</li></ul><p>希望这些小技巧能帮助您的宠物顺利度过换毛期！</p>', 'KNOWLEDGE', 'PUBLISHED', 456, NOW(), NOW()),
('救助日记：小白的故事', 1, '/api/images/articles/story1.jpg', '小白是一只被遗弃的橘猫，经过我们救助站的精心照料，现在已经恢复了健康，正在等待一个温暖的家。', '<p>2024年冬天，我们在小区垃圾桶旁发现了瑟瑟发抖的小白。</p><p>当时的它瘦骨嶙峋，毛发凌乱，眼神中充满了恐惧。</p><p>经过半年的精心照料，小白已经完全康复，变成了一只健康活泼的橘猫。</p><p>现在，小白正在等待一个爱它的主人，给它一个永远的家。</p>', 'NEWS', 'PUBLISHED', 312, NOW(), NOW()),
('领养前必读：你需要知道的那些事', 1, '/api/images/articles/guide.jpg', '领养宠物是一个重要的决定，本文将帮助您了解领养前需要考虑的各种因素和准备工作。', '<p>领养宠物是一件充满爱心的事情，但也需要做好充分准备：</p><h3>1. 时间准备</h3><p>宠物需要陪伴和照顾，每天至少需要1-2小时。</p><h3>2. 经济准备</h3><p>宠物食品、医疗、用品等费用，平均每月300-500元。</p><h3>3. 空间准备</h3><p>确保居住环境适合养宠物，房东或物业允许。</p><h3>4. 心理准备</h3><p>宠物可能会生病、变老，需要您不离不弃。</p>', 'KNOWLEDGE', 'PUBLISHED', 567, NOW(), NOW()),
('志愿者招募：周末救助活动', 1, '/api/images/articles/volunteer.jpg', '我们正在招募志愿者参加周末的流浪动物救助活动，欢迎有爱心的你加入我们！', '<p>活动时间：每周六上午9:00-12:00</p><p>活动地点：市中心公园及周边社区</p><p>活动内容：</p><ul><li>流浪动物投喂</li><li>救助信息收集</li><li>领养宣传推广</li></ul><p>报名方式：在个人中心提交志愿者申请</p>', 'VOLUNTEER', 'PUBLISHED', 234, NOW(), NOW()),
('猫咪行为解读：为什么猫会踩奶？', 1, '/api/images/articles/cat-behavior.jpg', '踩奶是猫咪的一种特殊行为，本文将为您解读这种行为背后的含义和原因。', '<p>很多铲屎官都见过猫咪踩奶的行为，这其实是猫咪表达满足和安全感的方式。</p><p>踩奶行为源于幼猫时期：</p><ul><li>小猫用这种方式刺激母猫分泌乳汁</li><li>成年后保留这种行为表示对环境的信任</li><li>通常伴随着呼噜声，表示非常放松</li></ul>', 'KNOWLEDGE', 'PUBLISHED', 389, NOW(), NOW());

-- ============================================
-- 4. 论坛帖子数据 (posts)
-- ============================================

INSERT INTO posts (user_id, title, summary, content, forum_category, status, view_count, like_count, created_at, updated_at) VALUES
(1, '我的领养经历分享：从犹豫到坚定', '分享一下我领养小白的经历，从最初的犹豫到现在的坚定，希望能给想要领养的朋友一些鼓励。', '<p>一年前，我还在犹豫要不要养宠物。</p><p>直到在领养平台看到了小白，那一刻我就知道，它就是我要找的那个小家伙。</p><p>现在小白已经是我生活中不可或缺的一部分，每天回家看到它在门口等我，所有的疲惫都消失了。</p><p>领养代替购买，给流浪动物一个家，你收获的将是一份无条件的爱。</p>', 'ADOPTION_EXPERIENCE', 'PUBLISHED', 234, 45, NOW(), NOW()),
(1, '新手养猫必看：从零开始的养猫指南', '作为一个养猫三年的铲屎官，总结了一些新手养猫的经验，希望能帮到刚入门的朋友。', '<p>养猫三年，踩过不少坑，分享一些经验：</p><h3>必备物品</h3><ul><li>猫砂盆和猫砂</li><li>猫粮和水碗</li><li>猫抓板</li><li>猫玩具</li></ul><h3>注意事项</h3><ul><li>定期驱虫和疫苗</li><li>保持环境干净</li><li>多陪伴互动</li></ul>', 'PET_CARE', 'PUBLISHED', 456, 89, NOW(), NOW()),
(1, '求助：猫咪不吃猫粮怎么办？', '家里的猫咪最近突然不吃猫粮了，试了很多办法都没用，有没有有经验的朋友支支招？', '<p>家里的猫咪最近突然不吃猫粮了，已经三天了。</p><p>试过的方法：</p><ul><li>换了一种猫粮</li><li>加热猫粮</li><li>拌罐头</li></ul><p>都没有效果，猫咪精神状态还好，就是不吃粮。有没有遇到类似情况的朋友？</p>', 'GENERAL', 'PUBLISHED', 123, 12, NOW(), NOW()),
(1, '周末救助活动回顾', '上周末参加了救助站的流浪动物救助活动，收获满满，分享一下活动照片和感受。', '<p>上周末参加了救助站组织的流浪动物救助活动。</p><p>我们一共救助了5只流浪猫和3只流浪狗，给它们投喂了食物和水，还帮其中几只找到了领养人。</p><p>虽然很累，但看到它们吃饱喝足的样子，一切都值得了。</p>', 'VOLUNTEER', 'PUBLISHED', 178, 34, NOW(), NOW()),
(1, '狗狗训练心得：如何教会狗狗握手', '分享一下我教狗狗握手的方法，其实很简单，只要有耐心，几天就能学会。', '<p>教狗狗握手其实很简单：</p><ol><li>让狗狗坐下，拿零食放在它面前</li><li>轻轻抬起它的一只前爪，说"握手"</li><li>给它零食奖励</li><li>重复练习，每天10-15分钟</li></ol><p>关键是要有耐心，不要着急，多给鼓励和奖励。</p>', 'PET_CARE', 'PUBLISHED', 289, 67, NOW(), NOW());

-- ============================================
-- 完成
-- ============================================

SELECT '种子数据导入完成！' AS message;
