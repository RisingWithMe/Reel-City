package com.example.reelcitydemo1010.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

//import com.example.reelcitydemo1010.viewmodel.MovieLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "reelcity.db";
    private static final int DATABASE_VERSION = 11;

    // 电影表相关常量---起写后面SQL语句的作用
    private static final String TABLE_MOVIES = "movies";    //表名movie
    //以下均为列名，与Movie.java中声明的相对应
    private static final String MOVIE_ID = "id";     //电影ID--SQL主键
    private static final String COLUMN_POSTER_URL = "poster_url";
    private static final String COLUMN_YEAR = "year";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_REVIEW = "review";
    private static final String COLUMN_TITLE = "title";

    // 场景表相关常量---起写后面SQL语句的作用
    private static final String TABLE_LOCATIONS = "locations";
    private static final String LOCATION_ID = "location_id";
    private static final String COLUMN_LOCATION_IMAGE_URL = "scene_image_url";
    private static final String COLUMN_LOCATION = "location";
    private static final String COLUMN_INTRODUCTION = "introduction";
    private static final String COLUMN_LOCATION_LATITUDE = "latitude";
    private static final String COLUMN_LOCATION_LONGITUDE = "longitude";

    // 场景（Scene）表相关常量
    private static final String TABLE_SCENES = "scenes";
    private static final String SCENE_ID = "movie_id";
    private static final String COLUMN_CONNECTED_MOVIE = "movie_id";   // 外键 → movies.id
    private static final String COLUMN_CONNECTED_LOCATION = "location_id"; // 外键 → locations.location_id
    private static final String COLUMN_SCENE_IMAGE_URL = "scene_image_url";
    private static final String COLUMN_SCENE_INTRODUCTION = "scene_introduction";
    private static final String COLUMN_SCENE_LATITUDE = "scene_latitude";
    private static final String COLUMN_SCENE_LONGITUDE = "scene_longitude";
    private static final String COLUMN_SCENE_DETAIL_LOCATION = "detail_location";

    // 打卡表
    private static final String TABLE_CHECKINS = "checkins";
    private static final String COLUMN_CHECKIN_ID = "checkin_id";
    private static final String COLUMN_CHECKIN_TIMESTAMP = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // 在类中添加清空方法
    public void clearAndRecreateDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();

        // 删除旧表
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCENES);
        //删除顺序很重要：先删子表（scenes、checkins），再删父表（locations、movies），避免外键约束冲突。
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHECKINS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOCATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVIES);

        // 创建新表
        onCreate(db);
        db.close();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建电影表---SQL语句
        String createMoviesTable = "CREATE TABLE " + TABLE_MOVIES + "(" +
                MOVIE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_POSTER_URL + " TEXT NOT NULL," +
                COLUMN_YEAR + " INTEGER NOT NULL," +
                COLUMN_DESCRIPTION + " TEXT," +
                COLUMN_REVIEW + " TEXT," +
                COLUMN_TITLE + " TEXT)";
        db.execSQL(createMoviesTable);

        // 创建位置表
        String createLocationsTable = "CREATE TABLE " + TABLE_LOCATIONS + "(" +
                LOCATION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_LOCATION_IMAGE_URL + " TEXT NOT NULL," +
                COLUMN_LOCATION + " TEXT NOT NULL," +
                COLUMN_INTRODUCTION + " TEXT," +
                COLUMN_LOCATION_LATITUDE + " REAL NOT NULL," +
                COLUMN_LOCATION_LONGITUDE + " REAL NOT NULL)";
        db.execSQL(createLocationsTable);

        // 创建场景表（scenes）——关联 movies 和 locations
        String createScenesTable = "CREATE TABLE " + TABLE_SCENES + "(" +
                SCENE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_CONNECTED_MOVIE + " INTEGER NOT NULL," +
                COLUMN_CONNECTED_LOCATION + " INTEGER NOT NULL," +
                COLUMN_SCENE_IMAGE_URL + " TEXT NOT NULL," +
                COLUMN_SCENE_INTRODUCTION + " TEXT," +
                COLUMN_SCENE_DETAIL_LOCATION + " TEXT," +  // <<< 新增字段
                COLUMN_SCENE_LATITUDE + " REAL NOT NULL," +
                COLUMN_SCENE_LONGITUDE + " REAL NOT NULL," +
                "FOREIGN KEY (" + COLUMN_CONNECTED_MOVIE + ") REFERENCES " + TABLE_MOVIES + "(" + MOVIE_ID + ") ON DELETE CASCADE," +
                "FOREIGN KEY (" + COLUMN_CONNECTED_LOCATION + ") REFERENCES " + TABLE_LOCATIONS + "(" + LOCATION_ID + ") ON DELETE CASCADE)";
        db.execSQL(createScenesTable);

        // 创建打卡表
        String createCheckinsTable = "CREATE TABLE " + TABLE_CHECKINS + "(" +
                COLUMN_CHECKIN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                LOCATION_ID + " INTEGER UNIQUE," +
                COLUMN_CHECKIN_TIMESTAMP + " INTEGER," +
                "FOREIGN KEY (" + LOCATION_ID + ") REFERENCES " +
                TABLE_LOCATIONS + "(" + LOCATION_ID + ") ON DELETE CASCADE)";
        db.execSQL(createCheckinsTable);

        // 插入示例数据
        insertSampleData(db);
    }

    private void insertSampleData(SQLiteDatabase db) {
        // 插入电影数据
        ////注意！！！电影的id一定不能重复！！！它是SQL中主键，这里为便于写数据后续操作才允许修改
        // 香港经典电影数据（豆瓣海报）
        insertMovie(db, 1, "无间道", "https://img3.doubanio.com/view/photo/m/public/p2564556863.webp", 2002, "经典香港警匪片", "精彩的枪战场景与身份错位的心理博弈");
        insertMovie(db, 2, "2046", "https://img1.doubanio.com/view/photo/s_ratio_poster/public/p2359293069.webp", 2004, "浪漫爱情故事", "王家卫式的时间迷宫与情感遗憾");
        insertMovie(db, 3, "东邪西毒", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p1982176012.webp", 1994, "武侠经典", "诗意江湖与孤独侠客的内心独白");
        insertMovie(db, 4, "黑社会", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2213462183.webp", 2005, "黑帮史诗", "权力更迭下的江湖规则崩塌");
        insertMovie(db, 5, "叶问", "https://img2.doubanio.com/view/photo/s_ratio_poster/public/p458263441.webp", 2008, "动作大片", "咏春拳宗师的民族气节与武德");
        insertMovie(db, 6, "喋血街头", "https://img2.doubanio.com/view/photo/s_ratio_poster/public/p1329107141.webp", 1990, "警匪动作片", "飞虎队员的兄弟情义与牺牲精神");
        insertMovie(db, 7, "古惑仔之胜者为王", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2614053953.webp", 1999, "犯罪剧情片", "古惑仔系列的巅峰之作，江湖道义与现实的碰撞");
        insertMovie(db, 8, "赌神", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p1986001156.webp", 1992, "动作喜剧", "小人物逆袭成为赌坛传奇的热血故事");
        insertMovie(db, 9, "大话西游之大圣娶亲", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2455050536.webp", 1995, "动作喜剧", "无厘头搞笑与家国情怀的完美结合");
        insertMovie(db, 10, "黑侠", "https://img1.doubanio.com/view/photo/s_ratio_poster/public/p2601528238.webp", 1986, "科幻动作", "赛博朋克风格下的末世英雄传说");
        insertMovie(db, 11, "喋血双雄", "https://img1.doubanio.com/view/photo/s_ratio_poster/public/p2554438688.webp", 1989, "警匪剧情片", "卧底警察在黑白两道间的挣扎与救赎");
        insertMovie(db, 12, "卧虎藏龙", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2908175252.webp", 2000, "武侠奇幻", "视觉奇观与东方美学的巅峰之作");
        insertMovie(db, 13, "龙虎门", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p1520857276.webp", 1997, "动作犯罪", "警察与毒枭的生死对决");
        insertMovie(db, 14, "逃学威龙", "https://img1.doubanio.com/view/photo/s_ratio_poster/public/p2002724530.webp", 1991, "武侠喜剧", "周星驰无厘头风格的里程碑作品");
        insertMovie(db, 15, "机动部队 PTU", "https://img2.doubanio.com/view/photo/s_ratio_poster/public/p2173360401.webp", 2003, "犯罪剧情", "黑帮家族内部的权力斗争与背叛");
        insertMovie(db, 16, "倩女幽魂", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2918554634.webp", 1987, "爱情奇幻", "人鬼情未了的凄美爱情故事");
        insertMovie(db, 17, "英雄本色", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2504997087.webp", 1986, "动作喜剧", "小人物对抗黑帮的热血故事");
        insertMovie(db, 18, "野兽刑警", "https://img1.doubanio.com/view/photo/s_ratio_poster/public/p2028302298.webp", 1998, "警匪动作", "飞虎队精英执行高风险任务");
        insertMovie(db, 19, "少林足球", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2507107765.webp", 2001, "科幻动作", "未来世界中的功夫英雄");
        insertMovie(db, 20, "黄飞鸿之西域雄狮", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2221508135.webp", 1999, "动作喜剧", "黄飞鸿系列中最具娱乐性的作品");
        // 插入位置数据
        insertLocation(db, 1, "香港岛 (Hong Kong Island)", "https://img95.699pic.com/photo/50131/9889.jpg_wh860.jpg", "香港政治、经济、金融中心，高楼林立。", 22.2783, 114.1747);
        insertLocation(db, 2, "中环 (Central)", "https://static.vrqjcs.com/web/work/2020/20200324132736766452.png", "主要商业区，摩天大楼密集，是多部警匪片的背景。", 22.2819, 114.1588);
        insertLocation(db, 3, "九龙 (Kowloon)", "https://imgs.699pic.com/images/500/260/823.jpg!seo.v1", "人口稠密，街道繁忙，充满了生活气息和霓虹灯光。", 22.32, 114.17);
        insertLocation(db, 4, "旺角 (Mong Kok)", "https://www.hongkongd.com/wp-content/uploads/2021/01/Cover-Mong-Kok_A2.jpg", "全球人口密度最高的地区之一，街头追逐戏的常见取景地。", 22.3188, 114.1694);
        insertLocation(db, 5, "新界 (New Territories)", "https://pic.huitu.com/pic/20250715/781364_20250715113542241225_0.jpg", "拥有广阔的自然风光和郊野公园，常用于拍摄户外场景。", 22.4, 114.1);
        insertLocation(db, 6, "维多利亚港 (Victoria Harbour)", "https://pic.huitu.com/pic/20251213/1977879_20251213175148398203_0.jpg", "世界三大夜景之一，香港的地标性景观。", 22.2988, 114.16);
        insertLocation(db, 7, "大屿山 (Lantau Island)", "https://pic.huitu.com/pic/20240817/3633036_20240817225943893231_0.jpg", "香港最大的岛屿，环境清幽，拥有大佛等景点。", 22.27, 113.95);
        insertLocation(db, 8, "大澳 (Tai O)", "https://ak-d.tripcdn.com/images/0104m120009ddriyyAEF9_W_1440_810_Q80.webp?proc=source%2ftrip", "被称为\"东方威尼斯\"的渔村，保留了传统的水上棚屋。", 22.255, 113.8667);
        insertLocation(db, 9, "太平山顶 (Victoria Peak)", "https://pic.huitu.com/pic/20250925/3758565_20250925104113803219_0.jpg", "俯瞰维多利亚港和香港天际线的最佳地点。", 22.2745, 114.1455);
        insertLocation(db, 10, "赤柱美利楼 (Murray House)", "https://tse2-mm.cn.bing.net/th/id/OIP-C.e4kFWcbXrJQqslWGd5GqQAHaE7?w=290&h=193&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", "富有殖民地色彩的古迹建筑，常用于表现怀旧或江湖情义场景。", 22.2223, 114.211);
        insertLocation(db, 11, "油麻地警署 (Yau Ma Tei Police Station)", "https://tse1-mm.cn.bing.net/th/id/OIP-C.Ok-9TjTipgvI3bv1oWUcBQHaE8?w=274&h=183&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", "爱德华式建筑风格，TVB剧集及电影中极具代表性的警署。", 22.3121, 114.1714);
        insertLocation(db, 12, "西环码头 (Western District Public Cargo Working Area)", "https://n.sinaimg.cn/sinacn20114/405/w2000h805/20190520/710a-hxhyium4254167.jpg", "因\"天空之镜\"般的景色成为热门打卡地，也是电影中帮派谈判的热门地。", 22.2892, 114.1268);
        insertLocation(db, 13, "庙街夜市 (Temple Street Night Market)", "https://www.bring-you.info/imgs/2025/02/temple-street-night-market-31.jpg", "充满市井气息的夜市，展现最地道的香港草根文化。", 22.3067, 114.1697);
        insertLocation(db, 14, "鲤鱼门 (Lei Yue Mun)", "https://tse3-mm.cn.bing.net/th/id/OIP-C.SbnCpROXoEqYWOI2DTNo2gHaE8?w=216&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", "著名的海鲜饮食区，保留了传统渔村风貌。", 22.2819, 114.2374);
        // 插入剧照数据
        insertScene(db, "陈永仁与刘建明天台对峙经典场景", "中环威灵顿街天台", 1, 2, "https://img3.doubanio.com/view/photo/m/public/p2228754233.webp", 22.2831, 114.1562);
        insertScene(db, "黑帮街头火拼，霓虹灯下的紧张对峙", "旺角山东街与砵兰街交叉口", 1, 4, "https://m.media-amazon.com/images/M/MV5BMzlmMTJjNzctMjZiZC00NDRlLWJhYzMtZDMyNmU3ODZhNDY4XkEyXkFqcGc@._V1_QL75_UX506_.jpg", 22.3198, 114.1705);
        insertScene(db, "周慕云在2046号列车上的时空迷离", "中环毕打街旧式唐楼走廊", 2, 2, "https://img9.doubanio.com/view/photo/l/public/p443320274.webp", 22.2825, 114.1571);
        insertScene(db, "欧阳锋守候在荒凉客栈，等待过客", "大澳棚屋区临水栈道", 3, 8, "https://img9.doubanio.com/view/photo/m/public/p2013630116.webp", 22.2547, 113.8672);
        insertScene(db, "帮派在警署外暗中交锋，权力暗流涌动", "油麻地警署正门台阶", 4, 11, "https://img1.doubanio.com/view/photo/m/public/p465757639.webp", 22.3123, 114.1712);
        insertScene(db, "叶问在武馆中传授咏春，弘扬武德", "赤柱美利楼二楼中庭", 5, 10, "https://img9.doubanio.com/view/photo/l/public/p2324104816.webp", 22.2225, 114.2108);
        insertScene(db, "三兄弟在异国街头浴血奋战", "九龙城寨旧址（现九龙城公园附近）", 6, 3, "https://tse4-mm.cn.bing.net/th/id/OIP-C.RuJkdvKYg5IPE5eUfaqOiwHaEK?w=276&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.3292, 114.1889);
        insertScene(db, "陈浩南与敌对帮派在庙街夜市对峙", "庙街天后庙前空地", 7, 13, "https://tse4-mm.cn.bing.net/th/id/OIP-C.o0p6FFvRjcbJJZGIGGsaigHaDj?w=329&h=167&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.3072, 114.1692);
        insertScene(db, "高进在豪华赌场中施展赌术", "中环皇后大道中某历史建筑内景", 8, 2, "https://tse3-mm.cn.bing.net/th/id/OIP-C.8_ZL-wp9Oqhx8oUCrdkXeAHaEJ?w=292&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.2820, 114.1580);
        insertScene(db, "至尊宝与紫霞仙子在山水间定情", "大屿山宝莲禅寺后山步道", 9, 7, "https://img9.doubanio.com/view/photo/m/public/p2272192174.webp", 22.2708, 113.9367);
        insertScene(db, "黑侠在密集楼宇间飞跃追击", "旺角通菜街后巷天桥", 10, 4, "https://tse2-mm.cn.bing.net/th/id/OIP-C.LW_UZSd_esrJyQ4z0aXE1gAAAA?w=183&h=190&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.3205, 114.1688);
        insertScene(db, "小庄与李鹰在教堂中的终极对决", "赤柱圣士提反书院小教堂", 11, 10, "https://tse1-mm.cn.bing.net/th/id/OIP-C.VHytJ5IRjrNYLr43uwVyXAHaDF?w=276&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.2231, 114.2095);
        insertScene(db, "李慕白与玉娇龙在竹海中轻功对决", "大屿山昂坪郊野竹林区", 12, 7, "https://tse2-mm.cn.bing.net/th/id/OIP-C.z6xztp0m-pewvynVpxfRfQHaEK?w=269&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.2580, 113.9350);
        insertScene(db, "龙虎门三兄弟在码头与黑帮终极火拼", "西环码头货运平台", 13, 12, "https://img1.doubanio.com/view/photo/sqxs/public/p2027295698.webp", 22.2895, 114.1270);
        insertScene(db, "周星星卧底警校的搞笑训练日常", "九龙油麻地警校操场", 14, 3, "https://tse3-mm.cn.bing.net/th/id/OIP-C.6yBfrq-gc0LsGDrG8QyO7gHaEe?w=258&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.3115, 114.1700);
        insertScene(db, "PTU小队在旺角街头彻夜搜寻失枪", "旺角弥敦道与亚皆老街交界", 15, 4, "https://tse2-mm.cn.bing.net/th/id/OIP-C.ckYoNDjPiWsG5jip2fV_nwHaEK?w=294&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.3185, 114.1670);
        insertScene(db, "宁采臣与聂小倩在古寺中人鬼相恋", "大澳杨侯古庙后院", 16, 8, "https://tse3-mm.cn.bing.net/th/id/OIP-C.iTxjjRBg7XqQK6pg8lQ78wHaEx?w=251&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.2549, 113.8680);
        insertScene(db, "小马哥叼着牙签在码头浴血复仇", "西环码头旧仓库区", 17, 12, "https://ts1.tc.mm.bing.net/th/id/OIP-C.tYqhGLGqQo8NOdUAMbKgegHaEK?rs=1&pid=ImgDetMain&o=7&rm=3", 22.2890, 114.1265);
        insertScene(db, "TOK与黑帮在狭窄街巷中肉搏", "油麻地上海街后巷", 18, 11, "https://img3.doubanio.com/view/photo/m/public/p2226779727.webp", 22.3130, 114.1720);
        insertScene(db, "少林队在荒废球场上演功夫足球奇迹", "新界沙田城门河畔废弃球场", 19, 5, "https://tse2-mm.cn.bing.net/th/id/OIP-C.GnGDWNr1lP6c2FoJLM2mNgAAAA?w=321&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.3830, 114.1860);
        insertScene(db, "黄飞鸿在洋人面前舞狮扬我国威", "中环大会堂广场", 20, 2, "https://img1.baidu.com/it/u=2833355283,983393102&fm=253&fmt=auto&app=120&f=JPEG?w=1106&h=500", 22.2835, 114.1550);
        insertScene(db, "刘建明与陈永仁警校同期的青春回忆", "九龙警察学院训练场", 1, 3, "https://m.media-amazon.com/images/M/MV5BNzI0NzY3NDUtNDRmZi00MmRmLWI4ODQtM2JlMGQwZGE2MGFlXkEyXkFqcGc@._V1_QL75_UX389_.jpg", 22.3280, 114.1870);
        insertScene(db, "周慕云与不同女子在2046房间中的情感纠葛", "中环鸭巴甸街旧公寓2046房", 2, 2, "https://img1.doubanio.com/view/photo/l/public/p443320158.webp", 22.2818, 114.1568);
        insertScene(db, "盲武士在沙漠边缘饮下最后一碗酒", "大屿山长沙海滩沙丘", 3, 7, "https://img1.doubanio.com/view/photo/m/public/p2013631820.webp", 22.2450, 113.9420);
        insertScene(db, "大D与乐少在废弃工厂中的权力清算", "新界葵涌工业区旧厂房", 4, 5, "https://img0.baidu.com/it/u=1922337836,827698869&fm=253&app=138&f=JPEG?w=1132&h=500", 22.3650, 114.1200);
        insertScene(db, "叶问与洪师傅在擂台上以武会友", "中环荷李活道武馆擂台", 5, 2, "https://img2.baidu.com/it/u=3838816763,2945366626&fm=253&fmt=auto&app=120&f=JPEG?w=889&h=500", 22.2805, 114.1560);
        insertScene(db, "宋子豪与高英培在餐厅中的惨烈复仇", "旺角西洋菜南街老式茶餐厅", 17, 4, "https://img0.baidu.com/it/u=2957004813,3453451817&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=537", 22.3200, 114.1680);
        insertScene(db, "紫霞仙子死于夕阳下城墙的经典镜头", "太平山顶凌霄阁观景台城墙", 9, 9, "https://puui.qpic.cn/vpic_cover/v3116wnpljs/v3116wnpljs_hz.jpg/1280?max_age=7776000", 22.2749, 114.1452);
        insertScene(db, "宁采臣与小倩在渔村躲避树妖追杀", "鲤鱼门三家村避风塘码头", 16, 14, "https://tse1-mm.cn.bing.net/th/id/OIP-C.B9cjJqe4AibsXl-dFREjOAHaE7?w=233&h=180&c=7&r=0&o=7&dpr=1.1&pid=1.7&rm=3", 22.2825, 114.2380);
        insertScene(db, "少林队在维港边球场进行全国决赛", "维多利亚港湾仔海滨临时球场", 19, 6, "https://n.sinaimg.cn/sinakd10121/759/w1920h1239/20221124/db31-16bf39bd46ec35eed1b2486e810780dd.jpg", 22.2880, 114.1720);
    }

    private long insertMovie(SQLiteDatabase db,
                             int id,
                             String title,
                             String posterUrl,
                             int year,
                             String description,
                             String review) {
        ContentValues values = new ContentValues();
        values.put(MOVIE_ID, id);
        values.put(COLUMN_TITLE, title);              // 第二个参数
        values.put(COLUMN_POSTER_URL, posterUrl);
        values.put(COLUMN_YEAR, year);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_REVIEW, review);
        return db.insert(TABLE_MOVIES, null, values);
    }

    private long insertLocation(SQLiteDatabase db,
                                int locationId,
                                String location,
                                String locationImageName,
                                String introduction,
                                double latitude,
                                double longitude) {
        ContentValues values = new ContentValues();
        values.put(LOCATION_ID, locationId);
        values.put(COLUMN_LOCATION_IMAGE_URL, locationImageName);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_INTRODUCTION, introduction);
        values.put(COLUMN_LOCATION_LATITUDE, latitude);
        values.put(COLUMN_LOCATION_LONGITUDE, longitude);
        return db.insert(TABLE_LOCATIONS, null, values);
    }

    private long insertScene(SQLiteDatabase db,
                             String introduction,
                             String detailLocation, // <<< 新增
                             int movieId,
                             int locationId,
                             String imageUrl,
                             double latitude,
                             double longitude) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SCENE_INTRODUCTION, introduction);
        values.put(COLUMN_SCENE_DETAIL_LOCATION, detailLocation); // <<< 新增
        values.put(COLUMN_CONNECTED_MOVIE, movieId);
        values.put(COLUMN_CONNECTED_LOCATION, locationId);
        values.put(COLUMN_SCENE_IMAGE_URL, imageUrl);
        values.put(COLUMN_SCENE_LATITUDE, latitude);
        values.put(COLUMN_SCENE_LONGITUDE, longitude);
        return db.insert(TABLE_SCENES, null, values);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCENES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHECKINS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOCATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVIES);
        onCreate(db);
    }

    // 获取所有电影
    public List<Movie> getAllMovies() {
        List<Movie> movieList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_MOVIES,
                null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                // Movie(int id, String title, String posterUrl, int year, String description, String review)
                Movie movie = new Movie(
                        cursor.getInt(cursor.getColumnIndexOrThrow(MOVIE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POSTER_URL)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_YEAR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW))
                );
                movieList.add(movie);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return movieList;
    }

    // 获取所有位置
    public List<Location> getAllLocations() {
        List<Location> locationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_LOCATIONS,
                null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Location location = new Location(
                        cursor.getInt(cursor.getColumnIndexOrThrow(LOCATION_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION_IMAGE_URL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INTRODUCTION)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LOCATION_LATITUDE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LOCATION_LONGITUDE))
                );
                locationList.add(location);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return locationList;
    }

    public List<Scene> getAllScenes() {
        List<Scene> sceneList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {
                SCENE_ID,
                COLUMN_CONNECTED_MOVIE,
                COLUMN_CONNECTED_LOCATION,
                COLUMN_SCENE_IMAGE_URL,
                COLUMN_SCENE_INTRODUCTION,
                COLUMN_SCENE_DETAIL_LOCATION,
                COLUMN_SCENE_LATITUDE,
                COLUMN_SCENE_LONGITUDE
        };

        Cursor cursor = db.query(
                TABLE_SCENES,
                columns,
                null, null, null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int sceneId = cursor.getInt(cursor.getColumnIndexOrThrow(SCENE_ID));
                int movieId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CONNECTED_MOVIE));
                int locationId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CONNECTED_LOCATION));
                String imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCENE_IMAGE_URL));
                String introduction = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCENE_INTRODUCTION));
                String detailLocation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCENE_DETAIL_LOCATION));
                double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SCENE_LATITUDE));
                double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SCENE_LONGITUDE));

                Scene scene = new Scene(sceneId, movieId, locationId, imageUrl, introduction, detailLocation, latitude, longitude);
                scene.setMovie_name(this.getMovieById(movieId).getTitle());
                scene.setLocation_name(this.getLocationById(locationId).getLocationName());
                sceneList.add(scene);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return sceneList;
    }

    /**
     * 搜索专用
     **/
    // 模糊搜索包含movieName的电影，返回电影ID列表
    public List<Integer> getMovieIdsByMovieName(String movieName) {
        List<Integer> movieIdList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = COLUMN_TITLE + " LIKE ?";
        String[] selectionArgs = {"%" + movieName + "%"};

        Cursor cursor = db.query(TABLE_MOVIES,
                new String[]{MOVIE_ID},  // 只查询ID列
                selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                int movieId = cursor.getInt(cursor.getColumnIndexOrThrow(MOVIE_ID));
                movieIdList.add(movieId);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return movieIdList;
    }

    // 根据位置名称搜索
    // 使用DISTINCT确保电影ID不重复
    public List<Integer> getMovieIdsByLocationName(String locationName) {
        List<Integer> movieIdList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " + LOCATION_ID +
                " FROM " + TABLE_LOCATIONS +
                " WHERE " + COLUMN_LOCATION + " LIKE ?";

        String[] selectionArgs = {"%" + locationName + "%"};

        Cursor cursor = db.rawQuery(query, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                int movieId = cursor.getInt(cursor.getColumnIndexOrThrow(LOCATION_ID));
                movieIdList.add(movieId);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return movieIdList;
    }

    /**
     * 获取专用
     **/

    // 1. 根据电影ID获取单部电影
    public Movie getMovieById(int id) {
        for (Movie m : getAllMovies()) {
            if (m.getId() == id) return m;
        }
        return null;
    }

    // 2. 根据多个电影ID获取多部电影
    public List<Movie> getMoviesByIds(List<Integer> movieIds) {
        List<Movie> movies = new ArrayList<>();
        if (movieIds == null || movieIds.isEmpty()) {
            return movies;
        }

        Map<Integer, Movie> movieMap = new HashMap<>();
        for (Movie movie : getAllMovies()) {
            movieMap.put(movie.getId(), movie);
        }

        for (Integer movieId : movieIds) {
            Movie movie = movieMap.get(movieId);
            if (movie != null) {
                movies.add(movie);
            }
        }
        return movies;
    }

    // 3. 根据位置ID获取单个位置（简化版）
    public Location getLocationById(int id) {
        for (Location l : getAllLocations()) {
            if (l.getId() == id) return l;
        }
        return null;
    }

    // 4. 根据多个位置ID获取多个位置
    public List<Location> getLocationsByIds(List<Integer> locationIds) {
        List<Location> locations = new ArrayList<>();
        if (locationIds == null || locationIds.isEmpty()) {
            return locations;
        }

        List<Location> allLocations = getAllLocations();
        Map<Integer, Location> locationMap = new HashMap<>();
        for (Location location : allLocations) {
            locationMap.put(location.getId(), location);
        }

        for (Integer locationId : locationIds) {
            Location location = locationMap.get(locationId);
            if (location != null) {
                locations.add(location);
            }
        }
        return locations;
    }

    // 5. 根据剧照ID获取单个剧照
    public Scene getSceneById(int sceneId) {
        List<Scene> allScenes = getAllScenes();
        for (Scene scene : allScenes) {
            if (scene.getSceneId() == sceneId) {
                return scene;
            }
        }
        return null;
    }

    // 6. 根据电影ID获取所有相关的剧照
    public List<Scene> getScenesByMovieId(int movieId) {
        List<Scene> result = new ArrayList<>();
        List<Scene> allScenes = getAllScenes();

        for (Scene scene : allScenes) {
            if (scene.getMovieId() == movieId) {
                result.add(scene);
            }
        }
        return result;
    }

    // 7. 根据位置ID获取所有相关的剧照（简化版）
    public List<Scene> getScenesByLocationId(int locationId) {
        List<Scene> result = new ArrayList<>();
        List<Scene> allScenes = getAllScenes();

        for (Scene scene : allScenes) {
            if (scene.getLocationId() == locationId) {
                result.add(scene);
            }
        }
        return result;
    }

    // 8. 根据地点ID获取相关电影
    public List<Movie> getMoviesByLocationId (int locationId) {
        List<Movie> movies = new ArrayList<>();
        List<Scene> scenesByLocation = getScenesByLocationId(locationId);

        // 去重：同一个位置可能有多个场景对应同一部电影
        Set<Integer> uniqueMovieIds = new HashSet<>();
        for (Scene scene : scenesByLocation) {
            uniqueMovieIds.add(scene.getMovieId());
        }

        for (Integer movieId : uniqueMovieIds) {
            Movie movie = getMovieById(movieId);
            if (movie != null) {
                movies.add(movie);
            }
        }
        return movies;
    }
    // 8. 根据地点ID获取相关电影
    public List<Location> getLocationsByMovieId (int movieId) {
        List<Location> locations = new ArrayList<>();
        List<Scene> scenesByMovie = getScenesByMovieId(movieId);

        // 去重：同一个位置可能有多个场景对应同一部电影
        Set<Integer> uniqueLocationIds = new HashSet<>();
        for (Scene scene : scenesByMovie) {
            uniqueLocationIds.add(scene.getMovieId());
        }

        for (Integer locationId : uniqueLocationIds) {
            Location location = getLocationById(locationId);
            if (location != null) {
                locations.add(location);
            }
        }
        return locations;
    }

    /**
     * 打卡专用
     **/
    public boolean addCheckIn(int locationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(LOCATION_ID, locationId);
        values.put(COLUMN_CHECKIN_TIMESTAMP, System.currentTimeMillis());
        long result = db.insertWithOnConflict(TABLE_CHECKINS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        return result != -1;
    }

    public boolean hasCheckIn(int locationId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT 1 FROM " + TABLE_CHECKINS + " WHERE " + LOCATION_ID + " = ? LIMIT 1";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(locationId)});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public int getTotalCheckIns() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CHECKINS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}

//    public List<Movie> getMoviesByIds(List<Integer> movieIds) {
//        List<Movie> movies = new ArrayList<>();
//        if (movieIds == null || movieIds.isEmpty()) {
//            return movies;
//        }
//
//        SQLiteDatabase db = this.getReadableDatabase();
//        StringBuilder placeholders = new StringBuilder();
//        for (int i = 0; i < movieIds.size(); i++) {
//            placeholders.append("?");
//            if (i < movieIds.size() - 1) {
//                placeholders.append(",");
//            }
//        }
//
//        String query = "SELECT * FROM " + TABLE_MOVIES +
//                " WHERE " + MOVIE_ID + " IN (" + placeholders + ")";
//        String[] selectionArgs = new String[movieIds.size()];
//        for (int i = 0; i < movieIds.size(); i++) {
//            selectionArgs[i] = String.valueOf(movieIds.get(i));
//        }
//
//        Map<Integer, Movie> movieMap = new HashMap<>();
//        Cursor cursor = db.rawQuery(query, selectionArgs);
//        if (cursor.moveToFirst()) {
//            do {
//                Movie movie = new Movie(
//                        cursor.getInt(cursor.getColumnIndexOrThrow(MOVIE_ID)),
//                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
//                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POSTER_URL)),
//                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_YEAR)),
//                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
//                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW))
//                );
//                movieMap.put(movie.getId(), movie);
//            } while (cursor.moveToNext());
//        }
//        cursor.close();
//
//        for (Integer id : movieIds) {
//            Movie movie = movieMap.get(id);
//            if (movie != null) {
//                movies.add(movie);
//            }
//        }
//        return movies;
//    }

//    public Movie getMovieById(int movieId) {
//        SQLiteDatabase db = this.getReadableDatabase();
//        String selection = MOVIE_ID + " = ?";
//        String[] selectionArgs = {String.valueOf(movieId)};
//        Cursor cursor = db.query(TABLE_MOVIES, null, selection, selectionArgs, null, null, null);
//        Movie movie = null;
//        if (cursor.moveToFirst()) {
//            movie = new Movie(
//                    cursor.getInt(cursor.getColumnIndexOrThrow(MOVIE_ID)),
//                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
//                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POSTER_URL)),
//                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_YEAR)),
//                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
//                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW))
//            );
//        }
//        cursor.close();
//        return movie;
//    }

// 根据电影ID和地点ID获取剧照
//    public Scene getSceneByMovieAndLocation(int movieId, int locationId) {
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String selection = COLUMN_CONNECTED_MOVIE + " = ? AND " +
//                COLUMN_CONNECTED_LOCATION + " = ?";
//        String[] selectionArgs = {String.valueOf(movieId), String.valueOf(locationId)};
//
//        Cursor cursor = db.query(
//                TABLE_SCENES,
//                null,
//                selection,
//                selectionArgs,
//                null, null, null
//        );
//
//        Scene scene = null;
//        if (cursor != null && cursor.moveToFirst()) {
//            String imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCENE_IMAGE_URL));
//            String introduction = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCENE_INTRODUCTION));
//            String detailLocation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCENE_DETAIL_LOCATION));
//            double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SCENE_LATITUDE));
//            double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SCENE_LONGITUDE));
//
//            scene = new Scene(movieId, locationId, imageUrl, introduction,
//                    detailLocation, latitude, longitude);
//
//            // 设置电影名称和地点名称
//            Movie movie = getMovieById(movieId);
//            Location location = getLocationById(locationId);
//            if (movie != null) {
//                scene.setMovie_name(movie.getTitle());
//            }
//            if (location != null) {
//                scene.setLocation_name(location.getLocationName());
//            }
//
//            cursor.close();
//        }
//        db.close();
//        return scene;
//    }
