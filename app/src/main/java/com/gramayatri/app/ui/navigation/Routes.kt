package com.gramayatri.app.ui.navigation

object Routes {
    const val ONBOARDING   = "onboarding"
    const val LOGIN        = "login"
    const val REGISTER     = "register"
    const val FORGOT_PW    = "forgot_password"
    const val DASHBOARD    = "dashboard"
    const val ROUTE_LIST   = "routes"
    const val ROUTE_DETAIL = "routeDetail/{routeId}"
    const val MAP          = "map"
    const val ALERTS       = "alerts"
    const val PROFILE      = "profile"
    
    // Admin Routes
    const val ADMIN_DASHBOARD = "adminDashboard"
    const val ADMIN_ROUTE_EDIT = "adminRouteEdit/{routeId}"

    fun routeDetail(routeId: String) = "routeDetail/$routeId"
    fun adminRouteEdit(routeId: String?) = if (routeId == null) "adminRouteEdit/new" else "adminRouteEdit/$routeId"
}
