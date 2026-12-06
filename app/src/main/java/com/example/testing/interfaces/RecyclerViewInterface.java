package com.example.testing.interfaces;

public interface RecyclerViewInterface {
    void onItemClick(int position, String email);

    void approve(int position,String email);
    void reject(int position, String email);
}
