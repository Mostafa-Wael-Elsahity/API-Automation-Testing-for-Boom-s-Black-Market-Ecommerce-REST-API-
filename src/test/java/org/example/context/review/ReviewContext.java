package org.example.context.review;

import org.example.POJOs.review.Review;

import java.util.ArrayList;
import java.util.List;

public class ReviewContext {
    private static final ThreadLocal<List<Review>> currentReviews = new ThreadLocal<>();

    public static void setReviews(List<Review> reviews) {
        currentReviews.set(reviews);
    }

    public static List<Review> getReviews() {
        if (currentReviews.get() == null) {
            currentReviews.set(new ArrayList<>());
        }
        return currentReviews.get();
    }

    public static Review createReview() {
        Review review = new Review();
        getReviews().add(review);
        return review;
    }

    public static void clear() {
        currentReviews.remove();
    }
}