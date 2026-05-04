package com.instabusiness.app.models;

import java.io.Serializable;
import java.util.List;

public class Influencer implements Serializable {
    public int id;
    public String name;
    public String initials;
    public int colorResId;
    public String domain;
    public String location;
    public long followers;
    public double engagement;
    public int postPrice;
    public int reelPrice;
    public int storyPrice;
    public int dealsCompleted;
    public boolean emailVerified;
    public boolean screenshotUploaded;
    public List<String> tags;
    public String username;
    public String bio;
    public double score;

    public Influencer(int id, String name, String initials, int colorResId,
                      String domain, String location, long followers,
                      double engagement, int postPrice, int reelPrice, int storyPrice,
                      int dealsCompleted, boolean emailVerified, boolean screenshotUploaded,
                      List<String> tags, String username, String bio) {
        this.id = id;
        this.name = name;
        this.initials = initials;
        this.colorResId = colorResId;
        this.domain = domain;
        this.location = location;
        this.followers = followers;
        this.engagement = engagement;
        this.postPrice = postPrice;
        this.reelPrice = reelPrice;
        this.storyPrice = storyPrice;
        this.dealsCompleted = dealsCompleted;
        this.emailVerified = emailVerified;
        this.screenshotUploaded = screenshotUploaded;
        this.tags = tags;
        this.username = username;
        this.bio = bio;
        this.score = (followers / 1000.0) * (engagement * 20);
    }

    public boolean isVerified() {
        return emailVerified && screenshotUploaded;
    }

    public boolean isTrusted() {
        return dealsCompleted >= 3;
    }

    public String formatFollowers() {
        if (followers >= 1_000_000) return String.format("%.1fM", followers / 1_000_000.0);
        if (followers >= 1_000) return String.format("%dK", followers / 1_000);
        return String.valueOf(followers);
    }

    public String formatAvgLikes() {
        long likes = Math.round(followers * engagement / 100.0);
        if (likes >= 1_000_000) return String.format("%.1fM", likes / 1_000_000.0);
        if (likes >= 1_000) return String.format("%dK", likes / 1_000);
        return String.valueOf(likes);
    }

    public String locationShort() {
        return location.length() >= 3 ? location.substring(0, 3) : location;
    }
}
