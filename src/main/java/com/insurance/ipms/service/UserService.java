package com.insurance.ipms.service;

import java.util.Optional;

import com.insurance.ipms.entity.User;

public interface UserService {

	public User saveUser(User user);
	public User registerUser(User user);
	public Optional<User> findByUsername(String username);
}
