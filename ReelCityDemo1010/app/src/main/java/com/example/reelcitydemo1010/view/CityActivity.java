package com.example.reelcitydemo1010.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.amap.api.maps.AMap;
import com.amap.api.maps.MapsInitializer;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.model.BitmapDescriptor;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.LatLngBounds;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.FutureTarget;
import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.ImageLoader;
import com.example.reelcitydemo1010.model.Scene;
import com.example.reelcitydemo1010.repository.BaseRepository;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CityActivity extends AppCompatActivity implements AMap.OnMapClickListener,
        AMap.OnMarkerClickListener {

    // ==================== 常量定义 ====================

    /** Intent 传递预选剧照 ID 列表的键名 */
    public static final String EXTRA_PRESELECTED_SCENE_ID = "extra_preselected_scene_id";  // 修改：改为单数，表示单个场景ID

    /** 日志标签 */
    private static final String TAG = "CityActivity";

    /** 香港地图中心点坐标（默认聚焦位置） */
    private static final LatLng HONG_KONG_CENTER = new LatLng(22.3193, 114.1694);
    // 新增：香港地理边界
    private static final LatLng HONG_KONG_SOUTH_WEST = new LatLng(22.00, 113.85);
    private static final LatLng HONG_KONG_NORTH_EAST = new LatLng(22.55, 114.45);
    private static final LatLngBounds HONG_KONG_BOUNDS = new LatLngBounds(
            HONG_KONG_SOUTH_WEST,
            HONG_KONG_NORTH_EAST
    );

    // ==================== 成员变量 ====================

    /** 高德地图视图控件 */
    private MapView mapView;

    /** 高德地图操作对象 */
    private AMap aMap;

    /** 底部详情面板的行为控制器 */
    private BottomSheetBehavior<View> bottomSheetBehavior;

    /** 底部面板中的图片、标题、副标题控件 */
    private ImageView ivSheetImage;
    private TextView tvSheetScene;
    private TextView tvSheetMovie;
    private TextView tvSheetLocation;

    /** 数据仓库（封装本地数据库操作） */
    private BaseRepository baseRepository;

    /** 标记（Marker）到其内容数据的映射 */
    private final Map<Marker, MarkerContent> markerContentMap = new HashMap<>();

    /** 剧照 ID 到对应 Marker 的映射（用于快速查找） */
    private final Map<Integer, Marker> sceneMarkerMap = new HashMap<>();  // 修改：键类型改为 Integer

    /** 预选中的剧照 ID（从 Intent 中传入） */
    private int preselectedSceneId = -1;  // 修改：改为单个ID，而不是列表

    /** 用于在后台线程加载标记图标的单线程线程池 */
    private final ExecutorService markerIconExecutor = Executors.newSingleThreadExecutor();

    /** 主线程 Handler，用于从后台线程切换回 UI 线程更新界面 */
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // ==================== Intent 构造方法 ====================

    /**
     * 创建启动 CityActivity 的 Intent（无预选剧照）
     */
    public static Intent createIntent(Context context) {
        return new Intent(context, CityActivity.class);
    }

    /**
     * 创建启动 CityActivity 的 Intent（带预选剧照）
     * 修改：只需要一个 sceneId 参数，而不是列表
     */
    public static Intent createIntent(Context context, int sceneId) {
        Intent intent = new Intent(context, CityActivity.class);
        intent.putExtra(EXTRA_PRESELECTED_SCENE_ID, sceneId);  // 修改：使用 putExtra 而不是 putStringArrayListExtra
        return intent;
    }

    // ==================== Activity 生命周期 ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ⚠ 高德地图合规要求：必须在初始化地图前同意隐私政策
        MapsInitializer.updatePrivacyShow(getApplicationContext(), true, true);
        MapsInitializer.updatePrivacyAgree(getApplicationContext(), true);

        setContentView(R.layout.activity_city);

        // 初始化数据仓库
        baseRepository = new BaseRepository(this);

        // 修改：从 Intent 中读取预选剧照 ID
        preselectedSceneId = getIntent().getIntExtra(EXTRA_PRESELECTED_SCENE_ID, -1);

        // 初始化地图视图
        mapView = findViewById(R.id.map_view);
        mapView.onCreate(savedInstanceState);
        aMap = mapView.getMap();
        configureMapUi();
        populateSceneMarkers(); // 改为加载剧照标记

        // 初始化底部详情面板
        View bottomSheet = findViewById(R.id.bottom_sheet);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        ivSheetImage = bottomSheet.findViewById(R.id.iv_sheet_image);
        tvSheetScene = bottomSheet.findViewById(R.id.tv_sheet_scene);
        tvSheetMovie = bottomSheet.findViewById(R.id.tv_sheet_movie);
        tvSheetLocation = bottomSheet.findViewById(R.id.tv_sheet_location);

    }

    /**
     * 配置高德地图的 UI 与交互行为
     */
    private void configureMapUi() {
        if (aMap == null) {
            return;
        }
        // 设置地图状态限制（禁止拖出香港）
        aMap.setMapStatusLimits(HONG_KONG_BOUNDS);
        // 默认聚焦香港中心，缩放级别 12（城市级别）
        aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(HONG_KONG_CENTER, 12f));
        // 设置点击监听器
        aMap.setOnMapClickListener(this);
        aMap.setOnMarkerClickListener(this);
        // 隐藏默认控件（提升 UI 简洁性）
        aMap.getUiSettings().setZoomControlsEnabled(false);
        aMap.getUiSettings().setLogoBottomMargin(-50);
        aMap.getUiSettings().setScaleControlsEnabled(false);
        aMap.getUiSettings().setMyLocationButtonEnabled(false);
    }

    /**
     * 从数据库加载所有剧照，并在地图上绘制对应标记
     */
    private void populateSceneMarkers() {
        if (aMap == null) {
            return;
        }
        // 清理旧数据
        markerContentMap.clear();
        sceneMarkerMap.clear();  // 修改：使用 Integer 类型的 Map
        aMap.clear();

        // 从仓库获取所有剧照数据
        List<Scene> scenes = baseRepository.getAllScenes();

        // 在后台线程加载所有标记的图片
        markerIconExecutor.execute(() -> {
            for (Scene scene : scenes) {
                // 同步加载剧照图片
                Bitmap sceneBitmap = loadSceneBitmap(scene.getImageUrl());
                // 构建标记内容对象
                LatLng latLng = new LatLng(scene.getLatitude(), scene.getLongitude());

                MarkerContent content = new MarkerContent(
                        scene.getSceneId(),  // 修改：直接使用 sceneId
                        scene.getMovie_name(),
                        scene.getIntroduction(),
                        scene.getDetailLocation(),
                        scene.getImageUrl()
                );

                // 切回主线程添加标记
                mainHandler.post(() -> addMarkerToMap(latLng, sceneBitmap, content));
            }
            // 所有标记加载完成后，尝试高亮预选剧照
            mainHandler.post(this::highlightPreselectedMarker);
        });
    }

    /**
     * 在地图上添加一个自定义标记
     */
    private void addMarkerToMap(LatLng latLng, Bitmap sceneBitmap, MarkerContent content) {
        if (aMap == null) return;

        // 将自定义 View 转为 Bitmap 作为 Marker 图标
        BitmapDescriptor icon = createMarkerIcon(sceneBitmap);
        MarkerOptions options = new MarkerOptions()
                .position(latLng)
                .icon(icon);
        Marker marker = aMap.addMarker(options);

        // 建立双向映射
        markerContentMap.put(marker, content);
        sceneMarkerMap.put(content.sceneId, marker);  // 修改：直接使用 sceneId 作为键
    }

    /**
     * 高亮预选中的剧照
     */
    private void highlightPreselectedMarker() {
        if (preselectedSceneId == -1) {  // 修改：检查单个ID
            return;
        }

        Marker marker = sceneMarkerMap.get(preselectedSceneId);  // 修改：直接通过ID获取
        if (marker != null) {
            MarkerContent content = markerContentMap.get(marker);
            if (content != null) {
                showBottomSheet(content);
                // 可选：将地图移动到标记位置
                aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                        marker.getPosition(), 15f));
                marker.showInfoWindow();
            }
        }
    }

    /**
     * 将自定义布局转为 Bitmap，用于 Marker 图标
     */
    private BitmapDescriptor createMarkerIcon(Bitmap sceneBitmap) {
        View markerView = LayoutInflater.from(this)
                .inflate(R.layout.view_marker_custom, null, false);
        ImageView imageView = markerView.findViewById(R.id.iv_marker_image);

        // 预处理：将 sceneBitmap 裁剪为居中正方形
        Bitmap squareBitmap = sceneBitmap != null
                ? cropToCenterSquare(sceneBitmap)
                : null;

        if (squareBitmap != null) {
            imageView.setImageBitmap(squareBitmap);
        }

        // 手动测量和布局
        markerView.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        int outerWidth = markerView.getMeasuredWidth();
        int outerHeight = markerView.getMeasuredHeight();
        markerView.layout(0, 0, outerWidth, outerHeight);

        // 手动计算内层位置
        float density = getResources().getDisplayMetrics().density;
        int innerSizePx = (int) (60 * density + 0.5f);
        int left = (outerWidth - innerSizePx) / 2;
        int top = (outerHeight - innerSizePx) / 2;

        // 创建 Bitmap
        Bitmap bitmap = Bitmap.createBitmap(outerWidth, outerHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // 临时移除 ImageView
        ViewGroup innerContainer = markerView.findViewById(R.id.inner_container);
        View imageContent = innerContainer.getChildAt(0);
        innerContainer.removeView(imageContent);

        markerView.draw(canvas); // 绘制外层 + 内层白色背景

        // 裁剪内层区域（60dp 圆角）
        float cornerRadiusPx = 12f * density;
        canvas.save();
        Path path = new Path();
        path.addRoundRect(left, top, left + innerSizePx, top + innerSizePx, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW);
        canvas.clipPath(path);

        // 手动绘制 ImageView 到正确位置
        imageView.layout(0, 0, innerSizePx, innerSizePx);
        canvas.save();
        canvas.translate(left, top);
        imageView.draw(canvas);
        canvas.restore();

        canvas.restore();

        // 恢复结构
        innerContainer.addView(imageContent, 0);

        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    /**
     * 同步加载网络图片为 Bitmap
     */
    private Bitmap loadSceneBitmap(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return null;
        }
        try {
            FutureTarget<Bitmap> futureTarget = Glide.with(getApplicationContext())
                    .asBitmap()
                    .load(imageUrl)
                    .submit(256, 256);
            Bitmap bitmap = futureTarget.get();
            Glide.with(getApplicationContext()).clear(futureTarget);
            return bitmap;
        } catch (Exception e) {
            Log.e(TAG, "Failed to load scene image: " + imageUrl, e);
            return null;
        }
    }

    /**
     * 显示底部详情面板
     */
    private void showBottomSheet(MarkerContent content) {
        tvSheetScene.setText(content.sceneIntroduction);
        tvSheetMovie.setText(content.movieTitle);
        tvSheetLocation.setText(content.detailLocation);
        ImageLoader.loadImage(ivSheetImage, content.sceneImageUrl, ivSheetImage);

        // 点击任意区域跳转剧照详情
        View.OnClickListener detailClickListener = v -> openSceneDetail(content.sceneId);
//        tvSheetSubtitle.setOnClickListener(detailClickListener);
//        tvSheetTitle.setOnClickListener(detailClickListener);
//        ivSheetImage.setOnClickListener(detailClickListener);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
    }

    /**
     * 隐藏底部详情面板
     */
    private void hideBottomSheet() {
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
    }

    // ==================== 地图点击回调 ====================
    @Override
    public void onMapClick(@NonNull LatLng latLng) {
        hideBottomSheet();
    }

    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        MarkerContent content = markerContentMap.get(marker);
        if (content != null) {
            showBottomSheet(content);
        }
        return true;
    }

    // ==================== 工具方法 ====================

    /**
     * 将输入 Bitmap 裁剪为居中正方形
     */
    private Bitmap cropToCenterSquare(Bitmap src) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) {
            return null;
        }

        int width = src.getWidth();
        int height = src.getHeight();
        int size = Math.min(width, height);

        int x = (width - size) / 2;
        int y = (height - size) / 2;

        try {
            return Bitmap.createBitmap(src, x, y, size, size);
        } catch (Exception e) {
            Log.e(TAG, "Failed to crop bitmap to square", e);
            return src;
        }
    }

    /**
     * 跳转到剧照详情页面
     */
    private void openSceneDetail(int sceneId) {
        Intent intent = new Intent(this, SceneDetailActivity.class);
        intent.putExtra(SceneDetailActivity.EXTRA_SCENE_ID, sceneId);
        startActivity(intent);
    }

    // ==================== 地图生命周期管理 ====================
    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        mapView.onDestroy();
        markerIconExecutor.shutdownNow();
        super.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    // ==================== 内部数据类 ====================

    /**
     * 标记内容数据封装类
     */
    private static class MarkerContent {
        final int sceneId; // 修改：直接使用 sceneId
        final String movieTitle;
        final String sceneIntroduction;
        final String detailLocation;
        final String sceneImageUrl;

        MarkerContent(int sceneId, String movieTitle, String sceneIntroduction,
                      String detailLocation, String sceneImageUrl) {
            this.sceneId = sceneId;
            this.movieTitle = movieTitle;
            this.sceneIntroduction = sceneIntroduction;
            this.detailLocation = detailLocation;
            this.sceneImageUrl = sceneImageUrl;
        }
    }
}