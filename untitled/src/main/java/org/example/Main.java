package org.example;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.FileWriter;
import java.io.IOException;

public class Main {
    static { System.loadLibrary(Core.NATIVE_LIBRARY_NAME); }

    public static void main(String[] args) {

        JFrame frame = new JFrame("Video Processing");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1400, 800);
        frame.setLayout(new BorderLayout());

        JPanel sliderPanel = new JPanel();
        sliderPanel.setLayout(new GridLayout(7, 4));

        JSlider redLowerSlider = new JSlider(0, 255, 0);
        JSlider greenLowerSlider = new JSlider(0, 255, 0);
        JSlider blueLowerSlider = new JSlider(0, 255, 0);

        JSlider redUpperSlider = new JSlider(0, 255, 255);
        JSlider greenUpperSlider = new JSlider(0, 255, 255);
        JSlider blueUpperSlider = new JSlider(0, 255, 255);

        JTextField redLowerTextField = new JTextField(String.valueOf(redLowerSlider.getValue()), 5);
        JTextField greenLowerTextField = new JTextField(String.valueOf(greenLowerSlider.getValue()), 5);
        JTextField blueLowerTextField = new JTextField(String.valueOf(blueLowerSlider.getValue()), 5);

        JTextField redUpperTextField = new JTextField(String.valueOf(redUpperSlider.getValue()), 5);
        JTextField greenUpperTextField = new JTextField(String.valueOf(greenUpperSlider.getValue()), 5);
        JTextField blueUpperTextField = new JTextField(String.valueOf(blueUpperSlider.getValue()), 5);

        sliderPanel.add(new JLabel("Red Lower"));
        sliderPanel.add(redLowerSlider);
        sliderPanel.add(redLowerTextField);
        sliderPanel.add(new JLabel("Green Lower"));
        sliderPanel.add(greenLowerSlider);
        sliderPanel.add(greenLowerTextField);
        sliderPanel.add(new JLabel("Blue Lower"));
        sliderPanel.add(blueLowerSlider);
        sliderPanel.add(blueLowerTextField);

        sliderPanel.add(new JLabel("Red Upper"));
        sliderPanel.add(redUpperSlider);
        sliderPanel.add(redUpperTextField);
        sliderPanel.add(new JLabel("Green Upper"));
        sliderPanel.add(greenUpperSlider);
        sliderPanel.add(greenUpperTextField);
        sliderPanel.add(new JLabel("Blue Upper"));
        sliderPanel.add(blueUpperSlider);
        sliderPanel.add(blueUpperTextField);

        JButton saveButton = new JButton("Save to File");
        sliderPanel.add(saveButton);

        frame.add(sliderPanel, BorderLayout.EAST);

        JLabel label = new JLabel();
        frame.add(label, BorderLayout.CENTER);

        JButton resetButton = new JButton("Reset");
        frame.add(resetButton, BorderLayout.SOUTH);

        frame.setVisible(true);

        VideoCapture camera = new VideoCapture(0);

        if (!camera.isOpened()) {
            System.out.println("Error");
            return;
        }

        Mat frameMat = new Mat();
        Mat mask = new Mat();
        Mat result = new Mat();

        ChangeListener sliderListener = e -> {
            redLowerTextField.setText(String.valueOf(redLowerSlider.getValue()));
            greenLowerTextField.setText(String.valueOf(greenLowerSlider.getValue()));
            blueLowerTextField.setText(String.valueOf(blueLowerSlider.getValue()));

            redUpperTextField.setText(String.valueOf(redUpperSlider.getValue()));
            greenUpperTextField.setText(String.valueOf(greenUpperSlider.getValue()));
            blueUpperTextField.setText(String.valueOf(blueUpperSlider.getValue()));

//            if (camera.read(frameMat)) {
//                Scalar lowerBound = new Scalar(blueLowerSlider.getValue(), greenLowerSlider.getValue(), redLowerSlider.getValue());
//                Scalar upperBound = new Scalar(blueUpperSlider.getValue(), greenUpperSlider.getValue(), redUpperSlider.getValue());
//
//                Core.inRange(frameMat, lowerBound, upperBound, mask);
//
//                Mat blackImage = Mat.zeros(frameMat.size(), CvType.CV_8UC1);
//
//                mask.copyTo(blackImage);
//
//                BufferedImage image = matToBufferedImage(blackImage);
//                label.setIcon(new ImageIcon(image));
//
//                frame.repaint();
//            }
        };

        redLowerSlider.addChangeListener(sliderListener);
        greenLowerSlider.addChangeListener(sliderListener);
        blueLowerSlider.addChangeListener(sliderListener);
        redUpperSlider.addChangeListener(sliderListener);
        greenUpperSlider.addChangeListener(sliderListener);
        blueUpperSlider.addChangeListener(sliderListener);

        ActionListener textFieldListener = e -> {
            try {
                redLowerSlider.setValue(Integer.parseInt(redLowerTextField.getText()));
                greenLowerSlider.setValue(Integer.parseInt(greenLowerTextField.getText()));
                blueLowerSlider.setValue(Integer.parseInt(blueLowerTextField.getText()));

                redUpperSlider.setValue(Integer.parseInt(redUpperTextField.getText()));
                greenUpperSlider.setValue(Integer.parseInt(greenUpperTextField.getText()));
                blueUpperSlider.setValue(Integer.parseInt(blueUpperTextField.getText()));
            } catch (NumberFormatException ex) {
                System.out.println(ex);
            }
        };

        redLowerTextField.addActionListener(textFieldListener);
        greenLowerTextField.addActionListener(textFieldListener);
        blueLowerTextField.addActionListener(textFieldListener);
        redUpperTextField.addActionListener(textFieldListener);
        greenUpperTextField.addActionListener(textFieldListener);
        blueUpperTextField.addActionListener(textFieldListener);

        saveButton.addActionListener(e -> {
            try (FileWriter writer = new FileWriter("slider_values.txt", true)) {
                writer.write("(" + redLowerSlider.getValue() + ", " + greenLowerSlider.getValue() + ", " + blueLowerSlider.getValue() + "), ");
                writer.write("(" + redUpperSlider.getValue() + ", " + greenUpperSlider.getValue() + ", " + blueUpperSlider.getValue() + ")\n");
                writer.write("\n");
            } catch (IOException ex) {
                System.out.println(ex);
            }
        });

        resetButton.addActionListener(e -> {
            redLowerSlider.setValue(0);
            greenLowerSlider.setValue(0);
            blueLowerSlider.setValue(0);
            redUpperSlider.setValue(255);
            greenUpperSlider.setValue(255);
            blueUpperSlider.setValue(255);

            redLowerTextField.setText(String.valueOf(redLowerSlider.getValue()));
            greenLowerTextField.setText(String.valueOf(greenLowerSlider.getValue()));
            blueLowerTextField.setText(String.valueOf(blueLowerSlider.getValue()));
            redUpperTextField.setText(String.valueOf(redUpperSlider.getValue()));
            greenUpperTextField.setText(String.valueOf(greenUpperSlider.getValue()));
            blueUpperTextField.setText(String.valueOf(blueUpperSlider.getValue()));
        });

        Mat hsv = new Mat();

        while (camera.read(frameMat)) {
            Scalar lowerBound = new Scalar(redLowerSlider.getValue(), greenLowerSlider.getValue(), blueLowerSlider.getValue());
            Scalar upperBound = new Scalar(redUpperSlider.getValue(), greenUpperSlider.getValue(), blueUpperSlider.getValue());

            Imgproc.cvtColor(frameMat, hsv, Imgproc.COLOR_BGR2HSV);

            Core.inRange(hsv, lowerBound, upperBound, mask);

            Mat blackImage = Mat.zeros(frameMat.size(), CvType.CV_8UC1);

            mask.copyTo(blackImage);

            BufferedImage image = matToBufferedImage(blackImage);
            label.setIcon(new ImageIcon(image));

            frame.repaint();
        }

        camera.release();
    }

    public static BufferedImage matToBufferedImage(Mat mat) {
        int type = BufferedImage.TYPE_BYTE_GRAY;
        int bufferSize = mat.channels() * mat.cols() * mat.rows();
        byte[] buffer = new byte[bufferSize];
        mat.get(0, 0, buffer);
        BufferedImage image = new BufferedImage(mat.cols(), mat.rows(), type);
        final byte[] targetPixels = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
        System.arraycopy(buffer, 0, targetPixels, 0, buffer.length);
        return image;
    }
}