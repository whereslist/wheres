package com.whereslist.api.model;

import java.io.Serializable;
import java.text.Normalizer;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "accounts_security_questions")
public final class AccountSecurityQuestion implements Serializable {

	/** The serialVersionUID. */
	private static final long serialVersionUID = -8188615055579913942L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@JoinColumn(name = "account_id", nullable = false)
	@JsonIgnore
	@ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER, optional = false) /* remover cascade */
	private Account account;

	@ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER, optional = false) /* remover cascade */
	@JoinColumn(name = "security_question_id", nullable = false)
	private SecurityQuestion securityQuestion;

	@JsonIgnore
	@NotBlank(message = "The answer cannot be blank")
	@Pattern(regexp = "^[a-zA-Z0-9]+$", message = "Answer must contain only letters or numbers")
	private String answer;

	public AccountSecurityQuestion() {
	}

	public AccountSecurityQuestion(Account account, SecurityQuestion securityQuestion, String answer) {
		this.account = account;
		this.securityQuestion = securityQuestion;
		this.answer = answer;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Account getAccount() {
		return account;
	}

	public void setAccount(Account account) {
		this.account = account;
	}

	public SecurityQuestion getSecurityQuestion() {
		return securityQuestion;
	}

	public void setSecurityQuestion(SecurityQuestion securityQuestion) {
		this.securityQuestion = securityQuestion;
	}

	public String getAnswer() {
		return answer;
	}

	public void setAnswer(String answer) {
		this.answer = answer;
	}

	public String getNormalizedAnswer() {
		return normalizeAnswer(answer);
	}

	private String normalizeAnswer(String answer) {

		String normalizedAnswer = answer.toLowerCase();

		normalizedAnswer = normalizedAnswer.replaceAll("\\s", "");

		normalizedAnswer = Normalizer.normalize(normalizedAnswer, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "");

		return normalizedAnswer;
	}

}
