package com.example.logboard;

public class Tile{
    public final String title;
    public final String iconName;
    public final Runnable onClick;
    public final Runnable onLongClick;   // can be null

    // Constructor
    public Tile(String title, String iconName, Runnable onClick, Runnable onLongClick){
        this.title = title;
        this.iconName = iconName;
        this.onClick = onClick;
        this.onLongClick = onLongClick;
    }
}
