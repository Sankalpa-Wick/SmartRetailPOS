package com.smartretail.pos;import com.formdev.flatlaf.FlatLightLaf;import com.smartretail.pos.ui.LoginFrame;import javax.swing.*;
public class Main{public static void main(String[]args){FlatLightLaf.setup();SwingUtilities.invokeLater(()->new LoginFrame().setVisible(true));}}
