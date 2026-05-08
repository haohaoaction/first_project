package com.ecommerce.onlineshopping.config;

import com.ecommerce.onlineshopping.model.Category;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.model.Shop;
import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.repository.CategoryRepository;
import com.ecommerce.onlineshopping.repository.ProductRepository;
import com.ecommerce.onlineshopping.repository.ShopRepository;
import com.ecommerce.onlineshopping.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private com.ecommerce.onlineshopping.repository.GoodsLanguageRepository goodsLanguageRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        // Clean up redundant table 'users' if it exists, as we use 'sys_user'
        try {
            jdbcTemplate.execute("DROP TABLE IF EXISTS users");
            System.out.println("Cleaned up redundant table 'users'.");
        } catch (Exception e) {
            System.err.println("Warning during cleanup: " + e.getMessage());
        }

        // Check if admin user exists
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            // Encrypt password (BCrypt)
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setEmail("admin@example.com");
            admin.setRole("ADMIN");
            admin.setNickname("Administrator");
            admin.setStatus(1);
            userRepository.save(admin);
            System.out.println("Test user 'admin' created with password '123456' (BCrypt)");
        }

        // Initialize Categories if empty
        Map<String, Long> categoryMap = new HashMap<>();
        if (categoryRepository.count() == 0) {
            // Level 1
            createCategory("电子产品", "Monitor", 1, null, 1);
            createCategory("时尚服饰", "Goods", 2, null, 1);
            createCategory("家居生活", "House", 3, null, 1);
            createCategory("美妆护肤", "Star", 4, null, 1);
            createCategory("食品饮料", "Food", 5, null, 1);
            
            // Level 2 (Mock IDs assuming auto-increment starts from 1)
            Long electronicsId = 1L; 
            Long fashionId = 2L;
            
            createCategory("手机", null, 1, electronicsId, 2);
            createCategory("笔记本", null, 2, electronicsId, 2);
            createCategory("男装", null, 1, fashionId, 2);
            createCategory("女装", null, 2, fashionId, 2);
            
            System.out.println("Test categories created");
            
            // Store IDs for product creation
            categoryMap.put("Electronics", 1L);
            categoryMap.put("Fashion", 2L);
            categoryMap.put("Home", 3L);
            categoryMap.put("Beauty", 4L);
            categoryMap.put("Food", 5L);
        } else {
             // Load existing category IDs (simplified)
             categoryMap.put("Electronics", 1L);
             categoryMap.put("Fashion", 2L);
             categoryMap.put("Home", 3L);
             categoryMap.put("Beauty", 4L);
             categoryMap.put("Food", 5L);
        }

        // 1. Ensure Global Shop Exists
        Long globalMerchantId = 1L; 
        User globalMerchant = userRepository.findById(globalMerchantId).orElse(null);
        
        // If ID 1 is not suitable or missing, create/find specific global merchant
        if (globalMerchant == null || !"MERCHANT".equals(globalMerchant.getRole())) {
            // Check if we already created a global official user
            Optional<User> existingGlobal = userRepository.findByUsername("global_shop");
            if (existingGlobal.isPresent()) {
                globalMerchant = existingGlobal.get();
            } else {
                User systemMerchant = new User();
                systemMerchant.setUsername("global_shop");
                systemMerchant.setPassword(passwordEncoder.encode("123456"));
                systemMerchant.setRole("MERCHANT");
                systemMerchant.setNickname("Global官方");
                systemMerchant.setEmail("admin@global.com");
                systemMerchant.setPhone("15600000000");
                systemMerchant.setStatus(1);
                userRepository.save(systemMerchant);
                globalMerchant = systemMerchant;
            }
        }
        
        Shop globalShop = shopRepository.findByMerchantId(globalMerchant.getId()).orElse(null);
        if (globalShop == null) {
            // Check if shop name already exists
            Optional<Shop> existingShop = shopRepository.findByShopName("Global 自营店");
            if (existingShop.isPresent()) {
                globalShop = existingShop.get();
            } else {
                globalShop = new Shop();
                globalShop.setMerchantId(globalMerchant.getId());
                globalShop.setShopName("Global 自营店");
                globalShop.setShopLogo("https://picsum.photos/100/100?random=99");
                globalShop.setStatus(1);
                shopRepository.save(globalShop);
                System.out.println("Global Official Shop created");
            }
        }

        // 2. Migrate Old Products (products with no shopId)
        List<Product> products = productRepository.findAll();
        for (Product p : products) {
            if (p.getShopId() == null) {
                // No shopId -> Global Shop
                p.setShopId(globalShop.getId());
                productRepository.save(p);
            }
        }

        // Initialize Products if empty
        if (productRepository.count() > 0) {
             updateLanguagesForExistingProducts(categoryMap, globalShop);
        } else {
            Product p1 = createProduct("金龙鱼Arowana花生油5L", "花生特香型食用植物调和油", new BigDecimal("89.90"), "https://img.alicdn.com/imgextra/i4/725677994/O1CN01N8x3zK28vIgjPqjXg_!!725677994.jpg", 100, categoryMap.get("Food"), globalShop);
            createLanguage(p1.getId(), "en-US", "Arowana Peanut Oil 5L", "Fragrant Peanut Blended Oil", "5L Bottle");
            createLanguage(p1.getId(), "ja-JP", "金龍魚Arowanaピーナッツ油5L", "香り高いピーナッツ調合油", "5Lボトル");
            createLanguage(p1.getId(), "ko-KR", "아로와나 땅콩유 5L", "고소한 땅콩 혼합유", "5L 병");

            Product p2 = createProduct("全棉时代PurCotton洗脸巾", "棉柔巾一次性洗脸巾 提货券", new BigDecimal("59.90"), "https://img.alicdn.com/imgextra/i3/2996653632/O1CN0171y0y71t0j0y0y0y0_!!2996653632.jpg", 50, categoryMap.get("Beauty"), globalShop);
            createLanguage(p2.getId(), "en-US", "PurCotton Disposable Face Towel", "Cotton Soft Tissue Voucher", "3 Packs");
            createLanguage(p2.getId(), "ja-JP", "PurCotton使い捨て洗顔タオル", "綿ソフトティッシュ引換券", "3パック");
            createLanguage(p2.getId(), "ko-KR", "코튼 에라 퍼코튼 페이스 타월", "일회용 순면 세안 수건 바우처", "3팩");

            Product p3 = createProduct("小米手环9 NFC版", "智能手环 运动计步心率监测", new BigDecimal("299.00"), "https://img.alicdn.com/imgextra/i2/1714128138/O1CN01y0y0y01t0j0y0y0y0_!!1714128138.jpg", 200, categoryMap.get("Electronics"), globalShop);
            createLanguage(p3.getId(), "en-US", "Xiaomi Smart Band 9 NFC", "Smart Fitness Tracker Heart Rate Monitor", "NFC Version");
            createLanguage(p3.getId(), "ja-JP", "Xiaomi Smart Band 9 NFC版", "スマートバンド 歩数計 心拍数モニター", "NFCバージョン");
            createLanguage(p3.getId(), "ko-KR", "샤오미 미 밴드 9 NFC 버전", "스마트 밴드 피트니스 트래커 심박수 모니터", "NFC 버전");

            Product p4 = createProduct("恰恰ChaCheer每日坚果400g", "混合坚果燕麦片 营养早餐", new BigDecimal("59.90"), "https://img.alicdn.com/imgextra/i1/725677994/O1CN01y0y0y01t0j0y0y0y0_!!725677994.jpg", 80, categoryMap.get("Food"), globalShop);
            createLanguage(p4.getId(), "en-US", "ChaCheer Daily Nuts 400g", "Mixed Nuts Oatmeal Nutritious Breakfast", "400g Bag");
            createLanguage(p4.getId(), "ja-JP", "ChaCheerデイリーナッツ400g", "ミックスナッツオートミール 栄養朝食", "400g袋");
            createLanguage(p4.getId(), "ko-KR", "차차 차 치어 데일리 넛 오트밀 400g", "믹스 견과류 오트밀 영양 아침 식사", "400g 봉지");

            Product p5 = createProduct("橘朵Judydoll腮红26号", "单色腮红 裸杏色", new BigDecimal("39.90"), "https://img.alicdn.com/imgextra/i4/2996653632/O1CN01y0y0y01t0j0y0y0y0_!!2996653632.jpg", 150, categoryMap.get("Beauty"), globalShop);
            createLanguage(p5.getId(), "en-US", "Judydoll Blush #26", "Monochrome Blush Nude Apricot", "#26");
            createLanguage(p5.getId(), "ja-JP", "Judydollチーク #26", "単色チーク ヌードアプリコット", "#26");
            createLanguage(p5.getId(), "ko-KR", "오렌지 블라썸 주디돌 블러쉬 No. 06", "단색 블러셔 누드 살구", "#26");

            Product p6 = createProduct("PlayStation 5 数字版", "索尼PS5游戏主机 国行正品", new BigDecimal("3899.00"), "https://img.alicdn.com/imgextra/i3/1714128138/O1CN01y0y0y01t0j0y0y0y0_!!1714128138.jpg", 100, categoryMap.get("Electronics"), globalShop);
            createLanguage(p6.getId(), "en-US", "PlayStation 5 Digital Edition", "Sony PS5 Game Console", "Digital Edition");
            createLanguage(p6.getId(), "ja-JP", "PlayStation 5 デジタル・エディション", "ソニーPS5ゲーム機", "デジタル版");
            createLanguage(p6.getId(), "ko-KR", "플레이스테이션 5 디지털 에디션", "소니 PS5 게임 콘솔", "디지털 에디션");

            Product p7 = createProduct("绿联65W氮化镓充电器", "PD快充头 适用于iPhone/MacBook", new BigDecimal("129.00"), "https://img.alicdn.com/imgextra/i1/1714128138/O1CN01y0y0y01t0j0y0y0y0_!!1714128138.jpg", 200, categoryMap.get("Electronics"), globalShop);
            createLanguage(p7.getId(), "en-US", "UGREEN 65W GaN Charger", "PD Fast Charger for iPhone/MacBook", "65W");
            createLanguage(p7.getId(), "ja-JP", "UGREEN 65W GaN充電器", "iPhone/MacBook用PD急速充電器", "65W");
            createLanguage(p7.getId(), "ko-KR", "그린링크 65W GaN 충전기", "iPhone/MacBook용 PD 고속 충전기", "65W");

            Product p8 = createProduct("蕉下Beneunder防晒衣女款", "UPF50+ 凉感透气防紫外线", new BigDecimal("299.00"), "https://img.alicdn.com/imgextra/i2/2996653632/O1CN01y0y0y01t0j0y0y0y0_!!2996653632.jpg", 150, categoryMap.get("Fashion"), globalShop);
            createLanguage(p8.getId(), "en-US", "Beneunder Sun Protection Clothing", "UPF50+ Cooling Breathable Anti-UV", "Women's");
            createLanguage(p8.getId(), "ja-JP", "Beneunder日焼け止め服（レディース）", "UPF50+ 接触冷感 通気性 UVカット", "レディース");
            createLanguage(p8.getId(), "ko-KR", "Beneunder 자외선 차단 의류 여성 스타일", "UPF50+ 쿨링 통기성 자외선 차단", "여성용");

            Product p9 = createProduct("曼秀雷敦Mentholatum润唇膏", "天然植物修护 无色男女通用", new BigDecimal("39.90"), "https://img.alicdn.com/imgextra/i3/725677994/O1CN01y0y0y01t0j0y0y0y0_!!725677994.jpg", 300, categoryMap.get("Beauty"), globalShop);
            createLanguage(p9.getId(), "en-US", "Mentholatum Lip Balm", "Natural Plant Repair Colorless Unisex", "3.5g");
            createLanguage(p9.getId(), "ja-JP", "メンソレータム薬用リップクリーム", "天然植物修復 無色 男女兼用", "3.5g");
            createLanguage(p9.getId(), "ko-KR", "맨쥬레이담Mentholatum립밤", "천연 식물 복구 무색 남녀 공용", "3.5g");

            Product p10 = createProduct("公牛BULL插排插座10模位", "新国标安全插座 全长1.8米", new BigDecimal("99.00"), "https://img.alicdn.com/imgextra/i4/1714128138/O1CN01y0y0y01t0j0y0y0y0_!!1714128138.jpg", 100, categoryMap.get("Home"), globalShop);
            createLanguage(p10.getId(), "en-US", "BULL Power Strip 10 Outlets", "Safety Socket 1.8m Cord", "10 Outlets");
            createLanguage(p10.getId(), "ja-JP", "BULL電源タップ 10個口", "安全ソケット 1.8mコード", "10個口");
            createLanguage(p10.getId(), "ko-KR", "BULL 파워 스트립 10구", "안전 소켓 1.8m 코드", "10구");

            Product p11 = createProduct("维达Vinda抽纸20包", "超韧3层 面巾纸整箱批发", new BigDecimal("59.90"), "https://img.alicdn.com/imgextra/i1/2996653632/O1CN01y0y0y01t0j0y0y0y0_!!2996653632.jpg", 200, categoryMap.get("Home"), globalShop);
            createLanguage(p11.getId(), "en-US", "Vinda Facial Tissue 20 Packs", "Ultra Strong 3-Ply Tissues", "20 Packs");
            createLanguage(p11.getId(), "ja-JP", "Vindaティッシュペーパー 20パック", "超強靭3層 フェイシャルティッシュ", "20パック");
            createLanguage(p11.getId(), "ko-KR", "빈다 티슈 20팩", "초강력 3겹 티슈 도매", "20팩");

            Product p12 = createProduct("MAC魅可口红Chili小辣椒", "经典复古红 哑光显白", new BigDecimal("190.00"), "https://img.alicdn.com/imgextra/i2/725677994/O1CN01y0y0y01t0j0y0y0y0_!!725677994.jpg", 150, categoryMap.get("Beauty"), globalShop);
            createLanguage(p12.getId(), "en-US", "MAC Lipstick Chili", "Classic Retro Red Matte", "Chili");
            createLanguage(p12.getId(), "ja-JP", "MACリップスティック Chili", "クラシックレトロレッド マット", "Chili");
            createLanguage(p12.getId(), "ko-KR", "MAC 립스틱 칠리", "클래식 레트로 레드 매트", "칠리");

            Product p13 = createProduct("凡士林Vaseline修护晶冻100g", "保湿滋润 防干裂身体乳", new BigDecimal("29.90"), "https://img.alicdn.com/imgextra/i3/2996653632/O1CN01y0y0y01t0j0y0y0y0_!!2996653632.jpg", 200, categoryMap.get("Beauty"), globalShop);
            createLanguage(p13.getId(), "en-US", "Vaseline Repairing Jelly 100g", "Moisturizing Anti-crack Body Lotion", "100g");
            createLanguage(p13.getId(), "ja-JP", "ヴァセリン ペトロリュームジェリー 100g", "保湿 乾燥肌対策 ボディローション", "100g");
            createLanguage(p13.getId(), "ko-KR", "바세린 리페어링 젤리 100g", "보습 갈라짐 방지 바디 로션", "100g");

            Product p14 = createProduct("洽洽ChaCheer焦糖瓜子500g", "大颗粒葵花籽 休闲零食", new BigDecimal("29.90"), "https://img.alicdn.com/imgextra/i4/725677994/O1CN01y0y0y01t0j0y0y0y0_!!725677994.jpg", 100, categoryMap.get("Food"), globalShop);
            createLanguage(p14.getId(), "en-US", "ChaCheer Caramel Sunflower Seeds 500g", "Large Seeds Casual Snack", "500g");
            createLanguage(p14.getId(), "ja-JP", "ChaCheerキャラメルひまわりの種 500g", "大粒 おやつ", "500g");
            createLanguage(p14.getId(), "ko-KR", "차차 카라멜 해바라기씨 500g", "대왕 해바라기씨 간식", "500g");

            Product p15 = createProduct("李锦记Lee Kum Kee生抽500ml", "精选生抽 酿造酱油", new BigDecimal("12.90"), "https://img.alicdn.com/imgextra/i1/725677994/O1CN01y0y0y01t0j0y0y0y0_!!725677994.jpg", 100, categoryMap.get("Food"), globalShop);
            createLanguage(p15.getId(), "en-US", "Lee Kum Kee Soy Sauce 500ml", "Selected Brewed Soy Sauce", "500ml");
            createLanguage(p15.getId(), "ja-JP", "李錦記 生抽醤油 500ml", "厳選醸造醤油", "500ml");
            createLanguage(p15.getId(), "ko-KR", "이금기 간장 500ml", "엄선된 양조 간장", "500ml");

            Product p16 = createProduct("怡宝C\'estbon纯净水555ml*24", "整箱饮用水 家庭装", new BigDecimal("22.90"), "https://img.alicdn.com/imgextra/i2/2996653632/O1CN01y0y0y01t0j0y0y0y0_!!2996653632.jpg", 50, categoryMap.get("Food"), globalShop);
            createLanguage(p16.getId(), "en-US", "C'estbon Purified Water 555ml*24", "Drinking Water Family Pack", "24 Bottles");
            createLanguage(p16.getId(), "ja-JP", "怡宝C'estbon純浄水 555ml*24", "飲料水 家庭用ケース", "24本");
            createLanguage(p16.getId(), "ko-KR", "이보 C'estbon 정제수 555ml*24", "식수 가정용 팩", "24병");

            Product p17 = createProduct("罗技G502 HERO游戏鼠标", "有线电竞鼠标 RGB灯光", new BigDecimal("199.00"), "https://img.alicdn.com/imgextra/i3/1714128138/O1CN01y0y0y01t0j0y0y0y0_!!1714128138.jpg", 100, categoryMap.get("Electronics"), globalShop);
            createLanguage(p17.getId(), "en-US", "Logitech G502 HERO Gaming Mouse", "Wired Esports Mouse RGB Lighting", "HERO");
            createLanguage(p17.getId(), "ja-JP", "ロジクール G502 HERO ゲーミングマウス", "有線eスポーツマウス RGBライト", "HERO");
            createLanguage(p17.getId(), "ko-KR", "로지텍 G502 HERO 게이밍 마우스", "유선 e스포츠 마우스 RGB 조명", "HERO");

            Product p18 = createProduct("南极人NanJiren无痕内衣", "舒适透气 无钢圈文胸", new BigDecimal("199.00"), "https://img.alicdn.com/imgextra/i4/2996653632/O1CN01y0y0y01t0j0y0y0y0_!!2996653632.jpg", 100, categoryMap.get("Fashion"), globalShop);
            createLanguage(p18.getId(), "en-US", "NanJiren Seamless Underwear", "Comfortable Breathable Wireless Bra", "Women's");
            createLanguage(p18.getId(), "ja-JP", "南極人NanJirenシームレス下着", "快適 通気性 ノンワイヤーブラ", "レディース");
            createLanguage(p18.getId(), "ko-KR", "난지런 NanJiren 심리스 속옷", "편안한 통기성 무선 브라", "여성용");

            Product p19 = createProduct("雷士NVC吸顶灯", "LED简约现代卧室灯", new BigDecimal("39.90"), "https://img.alicdn.com/imgextra/i1/1714128138/O1CN01y0y0y01t0j0y0y0y0_!!1714128138.jpg", 100, categoryMap.get("Home"), globalShop);
            createLanguage(p19.getId(), "en-US", "NVC Ceiling Light", "LED Simple Modern Bedroom Light", "LED");
            createLanguage(p19.getId(), "ja-JP", "雷士NVCシーリングライト", "LEDシンプルモダン寝室用ライト", "LED");
            createLanguage(p19.getId(), "ko-KR", "레이스 NVC 천장등", "LED 심플 모던 침실 조명", "LED");

            Product p20 = createProduct("完美日记Perfect Diary动物眼影盘", "十二色眼影 斑虎盘", new BigDecimal("129.00"), "https://img.alicdn.com/imgextra/i2/725677994/O1CN01y0y0y01t0j0y0y0y0_!!725677994.jpg", 100, categoryMap.get("Beauty"), globalShop);
            createLanguage(p20.getId(), "en-US", "Perfect Diary Animal Eyeshadow Palette", "12 Colors Tiger Palette", "Tiger");
            createLanguage(p20.getId(), "ja-JP", "Perfect Diary 動物アイシャドウパレット", "12色アイシャドウ 虎パレット", "虎");
            createLanguage(p20.getId(), "ko-KR", "퍼펙트 다이어리 동물 아이섀도우 팔레트", "12색 호랑이 팔레트", "호랑이");
            
            System.out.println("Test products created with shop info");
        }
    }

    private void updateLanguagesForExistingProducts(Map<String, Long> categoryMap, Shop globalShop) {
        List<Product> products = productRepository.findAll();
        for (Product p : products) {
            // Check if languages already exist to avoid duplicates if run multiple times
            // For simplicity in this demo, we just add them. Real app should check.
            
            if (p.getName().contains("金龙鱼")) {
                createLanguage(p.getId(), "en-US", "Arowana Peanut Oil 5L", "Fragrant Peanut Blended Oil", "5L Bottle");
                createLanguage(p.getId(), "ja-JP", "金龍魚Arowanaピーナッツ油5L", "香り高いピーナッツ調合油", "5Lボトル");
                createLanguage(p.getId(), "ko-KR", "아로와나 땅콩유 5L", "고소한 땅콩 혼합유", "5L 병");
            } else if (p.getName().contains("全棉时代")) {
                createLanguage(p.getId(), "en-US", "PurCotton Disposable Face Towel", "Cotton Soft Tissue Voucher", "3 Packs");
                createLanguage(p.getId(), "ja-JP", "PurCotton使い捨て洗顔タオル", "綿ソフトティッシュ引換券", "3パック");
                createLanguage(p.getId(), "ko-KR", "코튼 에라 퍼코튼 페이스 타월", "일회용 순면 세안 수건 바우처", "3팩");
            } else if (p.getName().contains("小米手环")) {
                createLanguage(p.getId(), "en-US", "Xiaomi Smart Band 9 NFC", "Smart Fitness Tracker Heart Rate Monitor", "NFC Version");
                createLanguage(p.getId(), "ja-JP", "Xiaomi Smart Band 9 NFC版", "スマートバンド 歩数計 心拍数モニター", "NFCバージョン");
                createLanguage(p.getId(), "ko-KR", "샤오미 미 밴드 9 NFC 버전", "스마트 밴드 피트니스 트래커 심박수 모니터", "NFC 버전");
            } else if (p.getName().contains("每日坚果")) {
                createLanguage(p.getId(), "en-US", "ChaCheer Daily Nuts 400g", "Mixed Nuts Oatmeal Nutritious Breakfast", "400g Bag");
                createLanguage(p.getId(), "ja-JP", "ChaCheerデイリーナッツ400g", "ミックスナッツオートミール 栄養朝食", "400g袋");
                createLanguage(p.getId(), "ko-KR", "차차 차 치어 데일리 넛 오트밀 400g", "믹스 견과류 오트밀 영양 아침 식사", "400g 봉지");
            } else if (p.getName().contains("Judydoll")) {
                createLanguage(p.getId(), "en-US", "Judydoll Blush #26", "Monochrome Blush Nude Apricot", "#26");
                createLanguage(p.getId(), "ja-JP", "Judydollチーク #26", "単色チーク ヌードアプリコット", "#26");
                createLanguage(p.getId(), "ko-KR", "오렌지 블라썸 주디돌 블러쉬 No. 06", "단색 블러셔 누드 살구", "#26");
            } else if (p.getName().contains("PlayStation")) {
                createLanguage(p.getId(), "en-US", "PlayStation 5 Digital Edition", "Sony PS5 Game Console", "Digital Edition");
                createLanguage(p.getId(), "ja-JP", "PlayStation 5 デジタル・エディション", "ソニーPS5ゲーム機", "デジタル版");
                createLanguage(p.getId(), "ko-KR", "플레이스테이션 5 디지털 에디션", "소니 PS5 게임 콘솔", "디지털 에디션");
            } else if (p.getName().contains("65W")) {
                createLanguage(p.getId(), "en-US", "UGREEN 65W GaN Charger", "PD Fast Charger for iPhone/MacBook", "65W");
                createLanguage(p.getId(), "ja-JP", "UGREEN 65W GaN充電器", "iPhone/MacBook用PD急速充電器", "65W");
                createLanguage(p.getId(), "ko-KR", "그린링크 65W GaN 충전기", "iPhone/MacBook용 PD 고속 충전기", "65W");
            } else if (p.getName().contains("Beneunder")) {
                createLanguage(p.getId(), "en-US", "Beneunder Sun Protection Clothing", "UPF50+ Cooling Breathable Anti-UV", "Women's");
                createLanguage(p.getId(), "ja-JP", "Beneunder日焼け止め服（レディース）", "UPF50+ 接触冷感 通気性 UVカット", "レディース");
                createLanguage(p.getId(), "ko-KR", "Beneunder 자외선 차단 의류 여성 스타일", "UPF50+ 쿨링 통기성 자외선 차단", "여성용");
            } else if (p.getName().contains("Mentholatum")) {
                createLanguage(p.getId(), "en-US", "Mentholatum Lip Balm", "Natural Plant Repair Colorless Unisex", "3.5g");
                createLanguage(p.getId(), "ja-JP", "メンソレータム薬用リップクリーム", "天然植物修復 無色 男女兼用", "3.5g");
                createLanguage(p.getId(), "ko-KR", "맨쥬레이담Mentholatum립밤", "천연 식물 복구 무색 남녀 공용", "3.5g");
            } else if (p.getName().contains("BULL")) {
                createLanguage(p.getId(), "en-US", "BULL Power Strip 10 Outlets", "Safety Socket 1.8m Cord", "10 Outlets");
                createLanguage(p.getId(), "ja-JP", "BULL電源タップ 10個口", "安全ソケット 1.8mコード", "10個口");
                createLanguage(p.getId(), "ko-KR", "BULL 파워 스트립 10구", "안전 소켓 1.8m 코드", "10구");
            } else if (p.getName().contains("Vinda")) {
                createLanguage(p.getId(), "en-US", "Vinda Facial Tissue 20 Packs", "Ultra Strong 3-Ply Tissues", "20 Packs");
                createLanguage(p.getId(), "ja-JP", "Vindaティッシュペーパー 20パック", "超強靭3層 フェイシャルティッシュ", "20パック");
                createLanguage(p.getId(), "ko-KR", "빈다 티슈 20팩", "초강력 3겹 티슈 도매", "20팩");
            } else if (p.getName().contains("MAC")) {
                createLanguage(p.getId(), "en-US", "MAC Lipstick Chili", "Classic Retro Red Matte", "Chili");
                createLanguage(p.getId(), "ja-JP", "MACリップスティック Chili", "クラシックレトロレッド マット", "Chili");
                createLanguage(p.getId(), "ko-KR", "MAC 립스틱 칠리", "클래식 레트로 레드 매트", "칠리");
            } else if (p.getName().contains("Vaseline")) {
                createLanguage(p.getId(), "en-US", "Vaseline Repairing Jelly 100g", "Moisturizing Anti-crack Body Lotion", "100g");
                createLanguage(p.getId(), "ja-JP", "ヴァセリン ペトロリュームジェリー 100g", "保湿 乾燥肌対策 ボディローション", "100g");
                createLanguage(p.getId(), "ko-KR", "바세린 리페어링 젤리 100g", "보습 갈라짐 방지 바디 로션", "100g");
            } else if (p.getName().contains("瓜子")) {
                createLanguage(p.getId(), "en-US", "ChaCheer Caramel Sunflower Seeds 500g", "Large Seeds Casual Snack", "500g");
                createLanguage(p.getId(), "ja-JP", "ChaCheerキャラメルひまわりの種 500g", "大粒 おやつ", "500g");
                createLanguage(p.getId(), "ko-KR", "차차 카라멜 해바라기씨 500g", "대왕 해바라기씨 간식", "500g");
            } else if (p.getName().contains("生抽")) {
                createLanguage(p.getId(), "en-US", "Lee Kum Kee Soy Sauce 500ml", "Selected Brewed Soy Sauce", "500ml");
                createLanguage(p.getId(), "ja-JP", "李錦記 生抽醤油 500ml", "厳選醸造醤油", "500ml");
                createLanguage(p.getId(), "ko-KR", "이금기 간장 500ml", "엄선된 양조 간장", "500ml");
            } else if (p.getName().contains("怡宝")) {
                createLanguage(p.getId(), "en-US", "C'estbon Purified Water 555ml*24", "Drinking Water Family Pack", "24 Bottles");
                createLanguage(p.getId(), "ja-JP", "怡宝C'estbon純浄水 555ml*24", "飲料水 家庭用ケース", "24本");
                createLanguage(p.getId(), "ko-KR", "이보 C'estbon 정제수 555ml*24", "식수 가정용 팩", "24병");
            } else if (p.getName().contains("G502")) {
                createLanguage(p.getId(), "en-US", "Logitech G502 HERO Gaming Mouse", "Wired Esports Mouse RGB Lighting", "HERO");
                createLanguage(p.getId(), "ja-JP", "ロジクール G502 HERO ゲーミングマウス", "有線eスポーツマウス RGBライト", "HERO");
                createLanguage(p.getId(), "ko-KR", "로지텍 G502 HERO 게이밍 마우스", "유선 e스포츠 마우스 RGB 조명", "HERO");
            } else if (p.getName().contains("内衣")) {
                createLanguage(p.getId(), "en-US", "NanJiren Seamless Underwear", "Comfortable Breathable Wireless Bra", "Women's");
                createLanguage(p.getId(), "ja-JP", "南極人NanJirenシームレス下着", "快適 通気性 ノンワイヤーブラ", "レディース");
                createLanguage(p.getId(), "ko-KR", "난지런 NanJiren 심리스 속옷", "편안한 통기성 무선 브라", "여성용");
            } else if (p.getName().contains("吸顶灯")) {
                createLanguage(p.getId(), "en-US", "NVC Ceiling Light", "LED Simple Modern Bedroom Light", "LED");
                createLanguage(p.getId(), "ja-JP", "雷士NVCシーリングライト", "LEDシンプルモダン寝室用ライト", "LED");
                createLanguage(p.getId(), "ko-KR", "레이스 NVC 천장등", "LED 심플 모던 침실 조명", "LED");
            } else if (p.getName().contains("Perfect Diary")) {
                createLanguage(p.getId(), "en-US", "Perfect Diary Animal Eyeshadow Palette", "12 Colors Tiger Palette", "Tiger");
                createLanguage(p.getId(), "ja-JP", "Perfect Diary 動物アイシャドウパレット", "12色アイシャドウ 虎パレット", "虎");
                createLanguage(p.getId(), "ko-KR", "퍼펙트 다이어리 동물 아이섀도우 팔레트", "12색 호랑이 팔레트", "호랑이");
            }
        }
    }

    private void createCategory(String name, String icon, Integer sortOrder, Long parentId, Integer level) {
        Category category = new Category();
        category.setName(name);
        category.setIcon(icon);
        category.setSortOrder(sortOrder);
        category.setParentId(parentId);
        category.setLevel(level);
        category.setStatus(1);
        categoryRepository.save(category);
    }

    private Product createProduct(String name, String desc, BigDecimal price, String img, Integer stock, Long categoryId, Shop shop) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setImageUrl(img);
        p.setStock(stock);
        p.setCategoryId(categoryId);
        p.setStatus(1);
        p.setSalesCount(0);
        
        if (shop != null) {
            p.setShopId(shop.getId());
        }
        
        return productRepository.save(p);
    }

    private void createLanguage(Long goodsId, String lang, String name, String desc, String spec) {
        Optional<com.ecommerce.onlineshopping.model.GoodsLanguage> existing = goodsLanguageRepository.findByGoodsIdAndLanguageType(goodsId, lang);
        
        com.ecommerce.onlineshopping.model.GoodsLanguage gl;
        if (existing.isPresent()) {
            gl = existing.get();
        } else {
            gl = new com.ecommerce.onlineshopping.model.GoodsLanguage();
            gl.setGoodsId(goodsId);
            gl.setLanguageType(lang);
        }
        
        gl.setName(name);
        gl.setDescription(desc);
        gl.setSpecifications(spec);
        goodsLanguageRepository.save(gl);
    }
}
