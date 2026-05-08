import requests
import pymysql
import time
import random
import argparse
import re
import sys

# Database Configuration
DB_CONFIG = {
    'host': 'localhost',
    'user': 'root',
    'password': '123456',
    'database': 'ecommerce_db',
    'charset': 'utf8mb4',
    'cursorclass': pymysql.cursors.DictCursor
}

# Crawler Configuration
BAIDU_IMAGE_URL = 'https://image.baidu.com/search/acjson'
HEADERS = {
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36',
    'Accept': 'text/plain, */*; q=0.01',
    'Accept-Language': 'zh-CN,zh;q=0.9',
    'Referer': 'https://image.baidu.com/',
    'Connection': 'keep-alive'
}

def get_db_connection():
    try:
        return pymysql.connect(**DB_CONFIG)
    except Exception as e:
        print(f"[Error] Database connection failed: {e}")
        sys.exit(1)

def search_image(keyword):
    """
    Search for images on Baidu Image Search and return the best URL.
    """
    params = {
        'tn': 'resultjson_com',
        'logid': '',
        'ipn': 'rj',
        'ct': '201326592',
        'is': '',
        'fp': 'result',
        'queryWord': keyword,
        'cl': '2',
        'lm': '-1',
        'ie': 'utf-8',
        'oe': 'utf-8',
        'adpicid': '',
        'st': '-1',
        'z': '',
        'ic': '0',
        'hd': '',
        'latest': '',
        'copyright': '',
        'word': keyword,
        's': '',
        'se': '',
        'tab': '',
        'width': '',
        'height': '',
        'face': '0',
        'istype': '2',
        'qc': '',
        'nc': '1',
        'fr': '',
        'expermode': '',
        'force': '',
        'pn': '0',
        'rn': '30',
        'gsm': '1e',
    }

    try:
        response = requests.get(BAIDU_IMAGE_URL, params=params, headers=HEADERS, timeout=10)
        response.encoding = 'utf-8'
        
        # Parse JSON
        try:
            data = response.json()
            if 'data' in data:
                for item in data['data']:
                    if 'thumbURL' in item and item['thumbURL']:
                        return item['thumbURL']
                    elif 'middleURL' in item and item['middleURL']:
                        return item['middleURL']
                    elif 'hoverURL' in item and item['hoverURL']:
                        return item['hoverURL']
        except ValueError:
            # Fallback regex if JSON fails (rare but possible with some anti-scraping)
            urls = re.findall(r'"thumbURL":"(.*?)"', response.text)
            if urls:
                return urls[0]
            
    except Exception as e:
        print(f"[Warning] Crawling failed for '{keyword}': {e}")
    
    return None

def update_products(limit=None, force=False):
    conn = get_db_connection()
    try:
        with conn.cursor() as cursor:
            # Select products
            sql = "SELECT id, name, image_url FROM goods_info"
            if not force:
                sql += " WHERE image_url IS NULL OR image_url = ''"
            if limit:
                sql += f" LIMIT {limit}"
            
            cursor.execute(sql)
            products = cursor.fetchall()
            
            print(f"[Info] Found {len(products)} products to process.")
            
            success_count = 0
            fail_count = 0
            
            for product in products:
                pid = product['id']
                name = product['name']
                
                print(f"[Processing] ID:{pid} Name: {name} ...", end="", flush=True)
                
                # Random delay
                time.sleep(random.uniform(1.0, 2.0))
                
                image_url = search_image(name)
                
                if image_url:
                    # Update DB
                    update_sql = "UPDATE goods_info SET image_url = %s WHERE id = %s"
                    cursor.execute(update_sql, (image_url, pid))
                    conn.commit()
                    print(f" [Success] -> {image_url[:50]}...")
                    success_count += 1
                else:
                    print(" [Failed] No image found.")
                    fail_count += 1
            
            print(f"\n[Summary] Processed: {len(products)}, Success: {success_count}, Failed: {fail_count}")
            
    finally:
        conn.close()

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description='Auto update product images via Baidu Image Search.')
    parser.add_argument('--limit', type=int, help='Limit the number of products to process')
    parser.add_argument('--force', action='store_true', help='Force update even if image_url exists')
    
    args = parser.parse_args()
    
    # Check if we need to install dependencies
    try:
        import requests
        import pymysql
    except ImportError:
        print("[Error] Missing dependencies. Please run: pip install requests pymysql")
        sys.exit(1)
        
    update_products(args.limit, args.force)
