import pymysql
import sys
import argparse

# Database Configuration
DB_CONFIG = {
    'host': 'localhost',
    'user': 'root',
    'password': '123456',
    'database': 'ecommerce_db',
    'charset': 'utf8mb4',
    'cursorclass': pymysql.cursors.DictCursor
}

# Simple translation map for demo purposes
TRANSLATION_MAP = {
    "en-US": {
        "手机": "Mobile Phone", "电脑": "Computer", "平板": "Tablet", "耳机": "Headphones",
        "手表": "Watch", "相机": "Camera", "电视": "TV", "冰箱": "Refrigerator",
        "洗衣机": "Washing Machine", "空调": "Air Conditioner", "衣服": "Clothes",
        "裤子": "Pants", "鞋子": "Shoes", "裙子": "Skirt", "外套": "Coat",
        "毛衣": "Sweater", "卫衣": "Hoodie", "衬衫": "Shirt", "T恤": "T-Shirt",
        "牛仔裤": "Jeans", "连衣裙": "Dress", "短裤": "Shorts", "食品": "Food",
        "饮料": "Beverage", "零食": "Snacks", "水果": "Fruit", "蔬菜": "Vegetables",
        "生鲜": "Fresh Food", "美妆": "Beauty", "护肤": "Skincare", "彩妆": "Makeup",
        "口红": "Lipstick", "面膜": "Mask", "洗发水": "Shampoo", "沐浴露": "Body Wash",
        "家居": "Home", "家具": "Furniture", "家纺": "Home Textile", "厨具": "Kitchenware",
        "灯具": "Lighting", "五金": "Hardware", "电子产品": "Electronics",
        "时尚服饰": "Fashion", "家居生活": "Home Life", "美妆护肤": "Beauty & Care",
        "食品饮料": "Food & Drink", "母婴用品": "Baby Products", "运动户外": "Sports & Outdoors",
        "汽车用品": "Automotive", "图书音像": "Books & Media", "医药保健": "Health & Medicine",
        "珠宝首饰": "Jewelry", "全棉时代": "PurCotton", "洗脸巾": "Face Towel",
        "金龙鱼": "Arowana", "花生油": "Peanut Oil", "小米": "Xiaomi", "手环": "Band",
        "NFC版": "NFC Version", "苹果": "Apple", "无线蓝牙耳机": "Wireless Bluetooth Earphones",
        "自营": "Self-operated", "官方": "Official", "旗舰店": "Flagship Store",
        "全球购": "Global Buy"
    },
    "ja-JP": {
        "手机": "携帯電話", "电脑": "パソコン", "平板": "タブレット", "耳机": "イヤホン",
        "手表": "腕時計", "相机": "カメラ", "电视": "テレビ", "冰箱": "冷蔵庫",
        "洗衣机": "洗濯機", "空调": "エアコン", "衣服": "服", "裤子": "ズボン",
        "鞋子": "靴", "裙子": "スカート", "外套": "コート", "毛衣": "セーター",
        "卫衣": "パーカー", "衬衫": "シャツ", "T恤": "Tシャツ", "牛仔裤": "ジーンズ",
        "连衣裙": "ワンピース", "短裤": "ショートパンツ", "食品": "食品",
        "饮料": "飲料", "零食": "スナック", "水果": "果物", "蔬菜": "野菜",
        "生鲜": "生鮮食品", "美妆": "化粧品", "护肤": "スキンケア", "彩妆": "メイクアップ",
        "口红": "口紅", "面膜": "マスク", "洗发水": "シャンプー", "沐浴露": "ボディウォッシュ",
        "家居": "ホーム", "家具": "家具", "家纺": "ホームテキスタイル", "厨具": "調理器具",
        "灯具": "照明", "五金": "ハードウェア", "电子产品": "電子製品",
        "时尚服饰": "ファッション", "家居生活": "ホーム＆ライフ", "美妆护肤": "美容・スキンケア",
        "食品饮料": "食品・飲料", "全棉时代": "PurCotton", "洗脸巾": "フェイスタオル",
        "金龙鱼": "Arowana", "花生油": "ピーナッツオイル", "小米": "Xiaomi", "手环": "バンド",
        "NFC版": "NFC版", "苹果": "Apple", "无线蓝牙耳机": "ワイヤレスイヤホン",
        "自营": "自営", "官方": "公式", "旗舰店": "旗艦店", "全球购": "グローバル購入"
    },
    "ko-KR": {
        "手机": "휴대전화", "电脑": "컴퓨터", "平板": "태블릿", "耳机": "이어폰",
        "手表": "시계", "相机": "카메라", "电视": "TV", "冰箱": "냉장고",
        "洗衣机": "세탁기", "空调": "에어컨", "衣服": "옷", "裤子": "바지",
        "鞋子": "신발", "裙子": "치마", "外套": "코트", "毛衣": "스웨터",
        "卫衣": "후드티", "衬衫": "셔츠", "T恤": "티셔츠", "牛仔裤": "청바지",
        "连衣裙": "원피스", "短裤": "반바지", "食品": "식품", "饮料": "음료",
        "零食": "간식", "水果": "과일", "蔬菜": "채소", "生鲜": "신선식품",
        "美妆": "메이크업", "护肤": "스킨케어", "彩妆": "색조화장품",
        "口红": "립스틱", "面膜": "마스크팩", "洗发水": "샴푸", "沐浴露": "바디워시",
        "家居": "홈", "家具": "가구", "家纺": "홈텍스타일", "厨具": "주방용품",
        "灯具": "조명", "五金": "하드웨어", "电子产品": "전자제품",
        "时尚服饰": "패션의류", "家居生活": "홈&라이프", "美妆护肤": "뷰티&스킨케어",
        "食品饮料": "식품&음료", "全棉时代": "PurCotton", "洗脸巾": "세안타월",
        "金龙鱼": "Arowana", "花生油": "땅콩기름", "小米": "샤오미", "手环": "밴드",
        "NFC版": "NFC버전", "苹果": "애플", "无线蓝牙耳机": "무선 블루투스 이어폰",
        "自营": "직영", "官方": "공식", "旗舰店": "플래그십 스토어", "全球购": "해외직구"
    }
}

def translate_text(text, lang):
    """
    Simple mock translation function.
    Replace known Chinese keywords with target language.
    """
    if not text:
        return text
    
    mapping = TRANSLATION_MAP.get(lang, TRANSLATION_MAP.get("en-US")) # Default to EN if lang map missing
    
    translated = text
    for cn, target in mapping.items():
        translated = translated.replace(cn, " " + target + " ")
    
    # Clean up spaces
    translated = " ".join(translated.split())
    return translated

def update_product_translations():
    conn = pymysql.connect(**DB_CONFIG)
    try:
        with conn.cursor() as cursor:
            # 1. Get all products
            cursor.execute("SELECT id, name, description, specifications FROM goods_info")
            products = cursor.fetchall()
            
            print(f"Found {len(products)} products. Processing...")
            
            count = 0
            # Define target languages
            target_langs = ['en-US', 'ja-JP', 'ko-KR']
            
            for p in products:
                pid = p['id']
                name = p['name']
                desc = p['description']
                spec = p['specifications']
                
                for lang in target_langs:
                    # Check if exists
                    cursor.execute("SELECT id FROM goods_language WHERE goods_id = %s AND language_type = %s", (pid, lang))
                    exists = cursor.fetchone()
                    
                    # Translate
                    t_name = translate_text(name, lang)
                    t_desc = translate_text(desc, lang)
                    t_spec = translate_text(spec, lang)
                    
                    if not exists:
                        # Insert
                        sql = """
                            INSERT INTO goods_language (goods_id, language_type, name, description, spec)
                            VALUES (%s, %s, %s, %s, %s)
                        """
                        cursor.execute(sql, (pid, lang, t_name, t_desc, t_spec))
                    else:
                        # Update
                        sql = """
                            UPDATE goods_language 
                            SET name = %s, description = %s, spec = %s
                            WHERE id = %s
                        """
                        cursor.execute(sql, (t_name, t_desc, t_spec, exists['id']))
                
                count += 1
            
            conn.commit()
            print(f"Updated translations for {count} products (x{len(target_langs)} languages).")
            
    finally:
        conn.close()

if __name__ == "__main__":
    update_product_translations()
