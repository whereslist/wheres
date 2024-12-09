package com.whereslist.api.shared.response;

import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import com.whereslist.api.shared.exception.AccessForbiddenException;
import com.whereslist.api.shared.exception.AccountNotFoundException;
import com.whereslist.api.shared.exception.ArgumentNullException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.MaxElementsExceededException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.shared.exception.ValidationDetail;
import com.whereslist.api.shared.exception.ValidationErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.BeanInstantiationException;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.beans.factory.UnsatisfiedDependencyException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.ConnectException;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class ControllerAdvice {

    @ExceptionHandler(AccessForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessForbiddenException(AccessForbiddenException accessForbiddenException) {
        return accessForbiddenException.getMessage();
    }

    /**
     * Handle the Spring Framework AccessDeniedException.
     *
     * @param accessDeniedException the exception.
     * @return the message.
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDeniedException(AccessDeniedException accessDeniedException) {
        return accessDeniedException.getMessage();
    }

    /**
     * Handle the Spring Framework AuthenticationException.
     *
     * @param authenticationException the exception.
     * @return the message.
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAuthenticationException(AuthenticationException authenticationException) {
        return authenticationException.getMessage();
    }

    /**
     * Handle the Spring Framework HttpRequestMethodNotSupportedException.
     *
     * @param httpRequestMethodNotSupportedException the exception.
     * @param response                               the http response.
     * @return the message.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String handleExceptions(HttpRequestMethodNotSupportedException httpRequestMethodNotSupportedException, HttpServletResponse response) {
        if (response.getStatus() == HttpServletResponse.SC_UNAUTHORIZED) {
            response.setHeader("WWW-Authenticate", "");
        }

        return httpRequestMethodNotSupportedException.getMessage();
    }

    /**
     * Handle the Spring Framework UsernameNotFoundException.
     *
     * @param usernameNotFoundException the exception.
     * @return the message.
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUsernameNotFoundException(UsernameNotFoundException usernameNotFoundException) {
        return usernameNotFoundException.getMessage();
    }

    /**
     * Handle the Java NoSuchElementException.
     *
     * @param noSuchElementException the exception
     * @return the message.
     */
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoSuchElementException(NoSuchElementException noSuchElementException) {
        return noSuchElementException.getMessage();
    }

    @ExceptionHandler(AccountNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleAccountNotFoundException(AccountNotFoundException accountNotFoundException) {
        return accountNotFoundException.getMessage();
    }

    @ExceptionHandler(ElementNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleElementNotFoundException(ElementNotFoundException elementNotFoundException) {
        return elementNotFoundException.getMessage();
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleEntityNotFoundException(EntityNotFoundException entityNotFoundException) {
        return entityNotFoundException.getMessage();
    }

    @ExceptionHandler(RecordNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleRecordNotFoundException(RecordNotFoundException recordNotFoundException) {
        return recordNotFoundException.getMessage();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgumentException(IllegalArgumentException illegalArgumentException) {
        return illegalArgumentException.getMessage();
    }

    @ExceptionHandler(ArgumentNullException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleArgumentNullException(ArgumentNullException argumentNullException) {
        return argumentNullException.getMessage();
    }

    @ExceptionHandler(MaxElementsExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleMaxElementsExceededException(MaxElementsExceededException maxElementsExceededException) {
        return maxElementsExceededException.getMessage();
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleConstraintViolationException(ConstraintViolationException constraintViolationException) {
        return constraintViolationException.getMessage();
    }

    @ExceptionHandler(ElementAlreadyPresentException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleElementAlreadyPresentException(ElementAlreadyPresentException elementAlreadyPresentException) {
        return elementAlreadyPresentException.getMessage();
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleIllegalStateException(IllegalStateException illegalStateException) {
        return illegalStateException.getMessage();
    }

    @ExceptionHandler(UnsatisfiedDependencyException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnsatisfiedDependency(UnsatisfiedDependencyException unsatisfiedDependencyException) {
        return unsatisfiedDependencyException.getMessage();
    }

    @ExceptionHandler(BeanCreationException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleBeanCreation(BeanCreationException beanCreationException) {
        return beanCreationException.getMessage();
    }

    @ExceptionHandler(BeanInstantiationException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleBeanInstantiation(BeanInstantiationException beanInstantiationException) {
        return beanInstantiationException.getMessage();
    }

    @ExceptionHandler(ConnectException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleConnectException(ConnectException connectException) {
        return connectException.getMessage();
    }

    @ExceptionHandler(ElasticsearchException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleElasticsearchException(ElasticsearchException elasticsearchException) {
        return elasticsearchException.getMessage();
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleDataAccessResourceFailure(DataAccessResourceFailureException dataAccessResourceFailureException) {
        return dataAccessResourceFailureException.getMessage();
    }

    /**
     * Handle the Java RuntimeException.
     *
     * @param runtimeException the exception.
     * @return the message.
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleRuntimeException(RuntimeException runtimeException) {
        return runtimeException.getMessage();
    }

    // a ser melhorado
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    ValidationErrorResponse handleMethodArgumentNotValidException(
            MethodArgumentNotValidException methodArgumentNotValidException) {
        ValidationErrorResponse error = new ValidationErrorResponse();
        for (FieldError fieldError : methodArgumentNotValidException.getBindingResult().getFieldErrors()) {
            error.getDetails().add(new ValidationDetail(fieldError.getField(), fieldError.getDefaultMessage()));
        }
        return error;
    }

    // a ser melhorado
    @ExceptionHandler(TransactionSystemException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleTransactionSystemException(TransactionSystemException transactionSystemException) {
        Throwable throwable = transactionSystemException.getCause();
        if (throwable instanceof ConstraintViolationException constraintViolationException) {
            return constraintViolationException.getMessage();
        }
        return null;
    }

}
