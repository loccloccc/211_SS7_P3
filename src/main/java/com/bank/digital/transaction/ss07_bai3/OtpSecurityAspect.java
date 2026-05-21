package com.bank.digital.transaction.ss07_bai3;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class OtpSecurityAspect {

    @Around("@annotation(requiresOtp)")
    public Object validateOtpAdvice(ProceedingJoinPoint joinPoint, RequiresOTP requiresOtp) throws Throwable {
        String otpValue = null;
        Object[] args = joinPoint.getArgs();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = signature.getParameterNames();

        for (int i = 0; i < parameterNames.length; i++) {
            if ("otp".equalsIgnoreCase(parameterNames[i])) {
                otpValue = (String) args[i];
                break;
            }
        }

        String methodName = signature.getName();

        if (otpValue == null || otpValue.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    String.format("Giao dịch '%s' thất bại: Mã OTP không được để trống!", methodName)
            );
        }

        if (!verifyOtpLogic(otpValue)) {
            throw new SecurityException(
                    String.format("Giao dịch '%s' thất bại: Mã OTP không chính xác hoặc đã hết hạn!", methodName)
            );
        }

        return joinPoint.proceed();
    }

    private boolean verifyOtpLogic(String otp) {
        return "123456".equals(otp);
    }
}
