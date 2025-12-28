package com.example.reelcitydemo1010.adapter;

import static com.example.reelcitydemo1010.Utils.ImageLoader.loadImage;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.reelcitydemo1010.*;
import com.example.reelcitydemo1010.Utils.ImageLoader;
import com.example.reelcitydemo1010.model.*;
import com.example.reelcitydemo1010.view.MovieDetailActivity;
import com.example.reelcitydemo1010.view.SceneDetailActivity;

import java.util.ArrayList;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<Movie> movieList;
    private int itemWidth; // 新增：item 宽度
    private OnItemClickListener onItemClickListener;
    private Context context;
    //ImageLoader imageLoader = new ImageLoader();
    public MovieAdapter(List<Movie> movieList) {
        this.movieList = movieList != null ? movieList : new ArrayList<>();
    }

    // 修改构造函数，传入 item 宽度
    public MovieAdapter(List<Movie> movieList, int itemWidth) {
        this.movieList = movieList != null ? movieList : new ArrayList<>();
        this.itemWidth = itemWidth;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        // 设置 item 宽度， itemWidth不为0就按双参构造的样式来
        ViewGroup.LayoutParams params = holder.itemView.getLayoutParams();
        if (itemWidth != 0) {
            params.width = itemWidth;
            holder.itemView.setLayoutParams(params);
        }
        // 绑定数据
        Movie movie = movieList.get(position);
        // 使用Glide加载网络图片或本地资源
        loadImage(holder.itemView, movie.getPosterUrl(), holder.ivMoviePoster);
        holder.tvMovieTitle.setText(movie.getTitle());
        //holder.tvMovieYear.setText(movie.getYear());//error
        //关键修改：将 int 类型的 year 转换为 String
        holder.tvMovieYear.setText(Integer.toString(movie.getYear()));
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(movie);
            }
            // 嵌套在 adapter 中的跳转，速度较慢
//            navigateToMovieDetail(movie);
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public void updateData(List<Movie> newMovies) {
        if (newMovies == null) {
            this.movieList = new ArrayList<>();
        } else {
            this.movieList = newMovies;
        }
        notifyDataSetChanged();
    }

    private void navigateToMovieDetail(Movie movie) {
        Intent intent = new Intent(context, MovieDetailActivity.class);
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, movie.getId());
        context.startActivity(intent);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(Movie movie);
    }

    // 更新数据的方法
    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView ivMoviePoster;
        TextView tvMovieTitle;
        TextView tvMovieYear;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            ivMoviePoster = itemView.findViewById(R.id.iv_movie_poster);
            tvMovieTitle = itemView.findViewById(R.id.tv_movie_title);
            tvMovieYear = itemView.findViewById(R.id.tv_movie_year);
        }
    }
}
