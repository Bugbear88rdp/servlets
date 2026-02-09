package ru.netology.repository;

import org.springframework.stereotype.Repository;
import ru.netology.model.Post;
import ru.netology.exception.NotFoundException;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class PostRepository {
  private final AtomicLong nextId = new AtomicLong(1);
  private final List<Post> posts = new ArrayList<>();
  private final Object lock = new Object();

  public List<Post> all() {
    synchronized (lock) {
      return posts.stream()
              .filter(p -> !p.isRemoved())
              .collect(Collectors.toList());
    }
  }

  public Optional<Post> getById(long id) {
    synchronized (lock) {
      return posts.stream()
              .filter(p -> p.getId() == id && !p.isRemoved())
              .findFirst();
    }
  }

  public Post save(Post post) {
    synchronized (lock) {
      if (post.getId() == 0) {
        final long id = nextId.getAndIncrement();
        final Post created = new Post(id, post.getContent());
        posts.add(created);
        return created;
      }

      for (int i = 0; i < posts.size(); i++) {
        Post existing = posts.get(i);
        if (existing.getId() == post.getId()) {
          if (existing.isRemoved()) {
            throw new NotFoundException("Post with id=" + post.getId() + " is removed");
          }
          final Post updated = new Post(post.getId(), post.getContent());
          posts.set(i, updated);
          return updated;
        }
      }

      throw new NotFoundException("Post with id=" + post.getId() + " not found");
    }
  }

  public void removeById(long id) {
    synchronized (lock) {
      for (Post post : posts) {
        if (post.getId() == id) {
          if (post.isRemoved()) {
            throw new NotFoundException("Post with id=" + id + " already removed");
          }
          post.setRemoved(true);
          return;
        }
      }
      throw new NotFoundException("Post with id=" + id + " not found");
    }
  }

}



//  public Optional<Post> getById(long id) {
//    return Optional.empty();
//  }
//
//  public Post save(Post post) {
//    return post;
//  }
//
//  public void removeById(long id) {
//  }
//}
