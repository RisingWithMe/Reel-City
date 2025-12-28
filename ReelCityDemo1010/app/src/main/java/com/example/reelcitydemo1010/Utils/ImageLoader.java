package com.example.reelcitydemo1010.Utils;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.DownsampleStrategy;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.example.reelcitydemo1010.R;

public class ImageLoader {
    private static final String TAG = "ImageLoader";

    public static void loadImage(View itemView, String imageUrl, ImageView imageView) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            Log.w(TAG, "Image URL is null or empty");
            imageView.setImageResource(R.drawable.default_image);
            return;
        }

        Log.d(TAG, "Loading image: " + imageUrl);

        try {
            if (imageUrl.startsWith("http")) {
                // 网络图片
                Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .apply(new RequestOptions()
                                .transform(new RoundedCorners(16))
                                .placeholder(R.drawable.default_image)
                                .error(R.drawable.default_image))
                        .into(imageView);
            } else {
                // 本地资源
                int resId = itemView.getResources().getIdentifier(
                        imageUrl, "drawable", itemView.getContext().getPackageName());

                if (resId != 0) {
                    Glide.with(itemView.getContext())
                            .load(resId)
                            .apply(new RequestOptions()
                                    .downsample(DownsampleStrategy.AT_LEAST) // 或使用FIT_CENTER
                                    .format(DecodeFormat.PREFER_RGB_565) // 16位色深，比ARGB_8888少一半内存
                                    .disallowHardwareConfig() // 避免硬件加速带来的问题
                                    .diskCacheStrategy(DiskCacheStrategy.ALL) // 缓存优化
                                    .skipMemoryCache(false) // 使用内存缓存
                                    .centerCrop()
                                    .transform(new RoundedCorners(16))
                                    .placeholder(R.drawable.default_image)
                                    .error(R.drawable.default_image))
                            .into(imageView);
                } else {
                    Log.w(TAG, "Local resource not found: " + imageUrl);
                    imageView.setImageResource(R.drawable.default_image);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Image load error: "+ imageUrl, e);
            imageView.setImageResource(R.drawable.default_image);
        }
    }
}