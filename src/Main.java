import java.awt.Font;
import java.awt.TextArea;
import java.io.File;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JSlider;
import javax.swing.event.*;
import java.awt.*;

import javax.imageio.ImageIO;
import javax.swing.*;

//-----------------------------------------------------------------------
//pente.java originally pente_java.rww (written by Dr. Roger Webster)	
//This code was modified by Chris Scott and Max Jacobs May 6, 1996.  
//re-Updated by Dr. Roger Webster April 2000
//re-Updated by Dr. Roger Webster August 2024
//re-Updated by Dr. Roger Webster January 2025
//         GiveToStudents Code
//--------------------------------------------------------------------------
public class Main {
	static Pente myGame;
	public static void main(String[] args) {
		myGame = new Pente();
	}
}