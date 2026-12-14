package it.esteco.stickyboard.web;

import it.esteco.stickyboard.Board;

public class Main {

    public static void main(String[] args) {
        new BoardServer(new Board()).createApp().start(7070);
    }
}
