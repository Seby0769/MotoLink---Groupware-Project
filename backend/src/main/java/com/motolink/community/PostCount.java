package com.motolink.community;

// Rezultatul unei interogari cu GROUP BY: cate like-uri sau comentarii are o postare
public interface PostCount {

    Long getPostId();

    Long getTotal();
}
