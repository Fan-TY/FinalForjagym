package com.sp.forjagym.controller;

import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

public final class CarritoSesion {

    private CarritoSesion() {
    }

    public static List<Long> obtener(HttpSession session) {
        Object valor = session.getAttribute(SesionClave.CARRITO);
        List<Long> carrito = new ArrayList<>();
        if (valor instanceof List<?> lista) {
            for (Object elemento : lista) {
                if (elemento instanceof Long id) {
                    carrito.add(id);
                }
            }
        }
        return carrito;
    }

    public static void guardar(HttpSession session, List<Long> carrito) {
        session.setAttribute(SesionClave.CARRITO, new ArrayList<>(carrito));
    }

    public static void vaciar(HttpSession session) {
        session.removeAttribute(SesionClave.CARRITO);
    }
}