package com.whereslist.api.account.control;

import com.whereslist.api.account.boundary.CustomUserDetailsService;
import com.whereslist.api.account.boundary.UserDetail;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailServiceImpl implements CustomUserDetailsService {

	private final AccountRepository accountRepository;

	public UserDetailServiceImpl(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return this.accountRepository.findByUsername(username).map(UserDetail::new)
				.orElseThrow(() -> new UsernameNotFoundException("Username not found: " + username));
	}
}
