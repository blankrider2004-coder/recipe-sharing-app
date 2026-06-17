package com.example.a3090_project.ui.reviews;

import android.media.Rating;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.Message;
import com.example.a3090_project.models.backendConnection;
import com.example.a3090_project.ui.recipe.RecipeAdapter;

import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {


    private List<Message> messages;
    private OnReviewClickListener listener;

    public interface OnReviewClickListener{
        void onReviewClick(Message message);
    }

    //adapter constructor
    public ReviewAdapter(List<Message> messages, OnReviewClickListener listener){
        this.messages = messages;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.card_recipe_review, parent, false);
        return new ReviewViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ReviewAdapter.ReviewViewHolder holder, int position) {
        //bind message to on screen card object that displays reviews
        Message message = messages.get(position);
        holder.reviewUsername.setText(message.getUser().getUsername());
        holder.reviewContent.setText(message.getContent());
        holder.reviewScore.setRating(message.getScore());


        if(App.getInstance().getCurrentUser().getModerator()){
            holder.deleteReview.setVisibility(View.VISIBLE);
        }
        holder.deleteReview.setOnClickListener(v -> {
            backendConnection backend = new backendConnection(v.getContext());
            backend.deleteReview(message.getId(), new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    Log.d("ReviewAdapter", "Message Sucessfully Deleted: " + message.toString());
                }
                @Override
                public void onError(String error) {
                    Log.e("ReviewAdapter", "Error Recieved: " + error);
                }
            });

        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReviewClick(message);
            }
        });
    }


    @Override
    public int getItemCount() {
        return messages.size();
    }

    public boolean listContains(String username){
        boolean contains = false;
        for(Message review : messages){
            if(review.getUser().getUsername() == username){
                contains = true;
            }
        }

        return contains;
    }

    public class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView reviewUsername, reviewContent;
        RatingBar reviewScore;
        Button deleteReview;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            reviewUsername = itemView.findViewById(R.id.ReviewUserId);
            reviewContent = itemView.findViewById(R.id.ReviewContent);
            reviewScore = itemView.findViewById(R.id.ReviewRating);
            deleteReview = itemView.findViewById(R.id.modDeleteReview);



        }
    }



}
