package com.ems.features.home;

import com.ems.data.dto.Employee;

class HomeModel {
    private final HomeView view;
    private final Employee currentUser;

    public HomeModel(HomeView view, Employee currentUser) {
        this.view = view;
        this.currentUser = currentUser;
    }

    public Employee getCurrentUser() {
        return currentUser;
    }
}
