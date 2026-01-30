package com.myalert.utils;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.myalert.model.LoginBean;
import com.myalert.session.SessionBean;

@WebFilter("/config/*")
public class AuthorizationFilter implements Filter {


    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

    	SessionBean sessionBean = (SessionBean)((HttpServletRequest)request).getSession().getAttribute("sessionBean");
    	LoginBean loginBean =null;
    	if(sessionBean !=null){
    	loginBean = sessionBean.getLoginBean();
    	}
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
        if (loginBean == null || !loginBean.isLoggedIn() && !uri.endsWith("login.xhtml")) {
            String contextPath = ((HttpServletRequest)request).getContextPath();
            ((HttpServletResponse)response).sendRedirect(contextPath + "/login.xhtml");
        }

        chain.doFilter(request, response);

    }

	@Override
	public void destroy() {

	}

	@Override
	public void init(FilterConfig arg0) throws ServletException {

	}
}