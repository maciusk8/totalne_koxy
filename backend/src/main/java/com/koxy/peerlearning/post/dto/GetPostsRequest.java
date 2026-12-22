package com.koxy.peerlearning.post.dto;

public record GetPostsRequest(int[] subjectQids, int[] lecturerQids, int[] editionQids, String sortCriteria, String sortType) {
}
