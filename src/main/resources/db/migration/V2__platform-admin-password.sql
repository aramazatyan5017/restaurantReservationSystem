 -- Create Platform Admin user
 -- Default password: Admin123!     hash: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
 -- Default password: kuku          hash: $2a$10$76qDUN5H.OZnzrrheW3K5OPuEiSo4uvjO77h0DU.A8hCQ6.dGwjOq
  INSERT INTO rb_user (created_at, updated_at, deleted, name, email, password, role, preferred_language, no_show_count, enabled)
  VALUES (
      NOW(),
      NOW(),
      FALSE,
      'Platform Admin',
      'hazatyan@gmail.com',
      '$2a$10$76qDUN5H.OZnzrrheW3K5OPuEiSo4uvjO77h0DU.A8hCQ6.dGwjOq',
      'PLATFORM_ADMIN',
      'EN',
      0,
      TRUE
  );

