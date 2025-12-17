
package the.lost.campus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class Game extends JFrame {
    public Game() {
        super("2D Educational Decision Game");
        setSize(1370, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        GamePanel panel = new GamePanel();
        setContentPane(panel);

        setLocationRelativeTo(null);
        setVisible(true);

        // Start warning
        JOptionPane.showMessageDialog(this, "Avoid the red borders!\nTouching them means Game Over.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Game::new);
    }
}

class GamePanel extends JPanel implements ActionListener {
    // Timers
    private Timer timer;          // game loop timer (~60 FPS)
    private Timer countdownTimer; // countdown timer (1s)

    // Q&A
    private String question;
    private String correctAns, wrongAns;
    private Rectangle correctBox = new Rectangle(0, 200, 150, 50);
    private Rectangle wrongBox   = new Rectangle(0, 400, 150, 50);
    private final Random rand = new Random();

    // State
    private int timeLeft = 60;
    private int score = 0;
    private boolean gameOver = false;

    // UI
   private final JButton restartButton = new JButton("Restart");

    public GamePanel() {
        setBackground(Color.WHITE);
        setFocusable(true);

        // Mouse click listener
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (gameOver) return;
                Point click = e.getPoint();

                if (correctBox.contains(click)) {
                    JOptionPane.showMessageDialog(GamePanel.this, "Correct!");
                    score += 10; 
                    generateQuestion();
                } else if (wrongBox.contains(click)) {
                    JOptionPane.showMessageDialog(GamePanel.this, "Wrong! Try again.");
                    score -= 5;
                    timeLeft -= 10; 
                    if (timeLeft <= 0) {
                        endGame("Game Over! Final Score: " + score);
                        return;
                    }
                    generateQuestion();
                }
                repaint();
            }
        });

        // Load questions
        loadQuestions();
        generateQuestion();

        // Game loop timer
        timer = new Timer(16, this);
        timer.start();

        // Countdown timer
        countdownTimer = new Timer(1000, e -> {
            if (!gameOver) {
                timeLeft--;
                if (timeLeft <= 0) {
                    endGame("Game Over! Final Score: " + score);
                }
                repaint();
            }
        });
        countdownTimer.start();

        // Restart button
        setLayout(null);
        restartButton.setBounds(20, 20, 120, 40);
        restartButton.setVisible(false);
        restartButton.addActionListener(e -> restartGame());
        add(restartButton);
    }

    // ✅ Load 20 questions per subject
    private void loadQuestions() {
        // Math (20)
        mathQuestions.add(new Question("Math: 12 × 8 = ?", "96", "98"));
        mathQuestions.add(new Question("Math: √81 = ?", "9", "8"));
        mathQuestions.add(new Question("Math: 25% of 200 = ?", "50", "40"));
        mathQuestions.add(new Question("Math: 15 + 27 = ?", "42", "40"));
        mathQuestions.add(new Question("Math: 100 ÷ 4 = ?", "25", "20"));
        mathQuestions.add(new Question("Math: 7 × 9 = ?", "63", "64"));
        mathQuestions.add(new Question("Math: 5² = ?", "25", "20"));
        mathQuestions.add(new Question("Math: 45 − 18 = ?", "27", "30"));
        mathQuestions.add(new Question("Math: 3³ = ?", "27", "9"));
        mathQuestions.add(new Question("Math: 2 × (10 + 5) = ?", "30", "25"));
        mathQuestions.add(new Question("Math: 1/2 of 60 = ?", "30", "20"));
        mathQuestions.add(new Question("Math: 14 × 3 = ?", "42", "41"));
        mathQuestions.add(new Question("Math: 100 − 75 = ?", "25", "20"));
        mathQuestions.add(new Question("Math: 9 × 11 = ?", "99", "100"));
        mathQuestions.add(new Question("Math: (8 × 7) ÷ 2 = ?", "28", "30"));
        mathQuestions.add(new Question("Math: 6² = ?", "36", "30"));
        mathQuestions.add(new Question("Math: 120 ÷ 12 = ?", "10", "12"));
        mathQuestions.add(new Question("Math: 5 × 15 = ?", "75", "70"));
        mathQuestions.add(new Question("Math: 200 ÷ 25 = ?", "8", "10"));
        mathQuestions.add(new Question("Math: (4 × 4) + 10 = ?", "26", "24"));

        // Practical Research (20)
        researchQuestions.add(new Question("Research: First step in research process?", "Identifying the problem", "Writing the conclusion"));
        researchQuestions.add(new Question("Research: A hypothesis is best described as?", "An educated guess", "A proven fact"));
        researchQuestions.add(new Question("Research: Research design defines?", "The plan for the study", "The final results"));
        researchQuestions.add(new Question("Research: Valid data means?", "Accurate and reliable", "Fabricated"));
        researchQuestions.add(new Question("Research: Literature review purpose?", "Provide background and context", "Write the conclusion"));
        researchQuestions.add(new Question("Research: Sampling is?", "Selecting participants", "Writing results"));
        researchQuestions.add(new Question("Research: Qualitative research focuses on?", "Meaning and experiences", "Numbers only"));
        researchQuestions.add(new Question("Research: Quantitative research focuses on?", "Numerical data", "Feelings only"));
        researchQuestions.add(new Question("Research: A survey is used for?", "Collecting data", "Analyzing results only"));
        researchQuestions.add(new Question("Research: Research ethics require?", "Honesty and integrity", "Cheating"));
        researchQuestions.add(new Question("Research: A variable is?", "A factor that can change", "Always constant"));
        researchQuestions.add(new Question("Research: Independent variable?", "The cause", "The effect"));
        researchQuestions.add(new Question("Research: Dependent variable?", "The effect", "The cause"));
        researchQuestions.add(new Question("Research: Research title should be?", "Clear and concise", "Confusing"));
        researchQuestions.add(new Question("Research: Abstract contains?", "A summary of the study", "References only"));
        researchQuestions.add(new Question("Research: Data analysis means?", "Interpreting collected data", "Writing the introduction"));
        researchQuestions.add(new Question("Research: Conclusion is based on?", "Findings and analysis", "Hypothesis only"));
        researchQuestions.add(new Question("Research: Research instrument example?", "Questionnaire", "Bibliography"));
        researchQuestions.add(new Question("Research: Valid source is?", "Peer-reviewed journal", "Random blog"));
        researchQuestions.add(new Question("Research: Plagiarism is?", "Copying without credit", "Original writing"));

        // Physical Science (20)
        scienceQuestions.add(new Question("Science: Water formula?", "H2O", "HO2"));
        scienceQuestions.add(new Question("Science: Force = ?", "Mass × Acceleration", "Energy × Time"));
        scienceQuestions.add(new Question("Science: Earth revolves around the?", "Sun", "Moon"));
        scienceQuestions.add(new Question("Science: Speed formula?", "Distance ÷ Time", "Mass ÷ Volume"));
        scienceQuestions.add(new Question("Science: Gravity pulls objects?", "Downward", "Upward"));
        scienceQuestions.add(new Question("Science: Solid to liquid phase change?", "Melting", "Freezing"));
        scienceQuestions.add(new Question("Science: Liquid to gas phase change?", "Evaporation", "Condensation"));
        scienceQuestions.add(new Question("Science: Gas to liquid phase change?", "Condensation", "Evaporation"));
        scienceQuestions.add(new Question("Science: Newton’s 3rd law?", "Action-Reaction", "Gravity only"));
        scienceQuestions.add(new Question("Science: SI unit of energy?", "Joule", "Watt"));
        scienceQuestions.add(new Question("Science: Heat transfer by contact?", "Conduction", "Radiation"));
        scienceQuestions.add(new Question("Science: Heat transfer by waves?", "Radiation", "Conduction"));
        scienceQuestions.add(new Question("Science: Heat transfer by fluid motion?", "Convection", "Conduction"));
        scienceQuestions.add(new Question("Science: Atom is the smallest unit of?", "Matter", "Energy"));
        scienceQuestions.add(new Question("Science: Proton charge?", "Positive", "Negative"));
        scienceQuestions.add(new Question("Science: Electron charge?", "Negative", "Positive"));
        scienceQuestions.add(new Question("Science: Neutron charge?", "Neutral", "Positive"));
        scienceQuestions.add(new Question("Science: Chemical change example?", "Burning", "Cutting"));
        scienceQuestions.add(new Question("Science: Physical change example?", "Melting", "Rusting"));
        scienceQuestions.add(new Question("Science: Renewable energy example?", "Solar", "Coal"));

        // Oral Communication (20)
        oralComQuestions.add(new Question("Oral Com: Effective communication requires?", "Clarity", "Confusion"));
        oralComQuestions.add(new Question("Oral Com: Non-verbal communication includes?", "Gestures", "Equations"));
        oralComQuestions.add(new Question("Oral Com: Listening is?", "Active process", "Passive only"));
        oralComQuestions.add(new Question("Oral Com: Public speaking needs?", "Confidence", "Fear"));
        oralComQuestions.add(new Question("Oral Com: Communication model includes?", "Sender & Receiver", "Receiver only"));
        oralComQuestions.add(new Question("Oral Com: Feedback is?", "Response", "Silence only"));
        oralComQuestions.add(new Question("Oral Com: Eye contact shows?", "Engagement", "Disinterest"));
        oralComQuestions.add(new Question("Oral Com: Tone of voice conveys?", "Emotion", "Numbers"));
        oralComQuestions.add(new Question("Oral Com: Persuasive speech aims to?", "Convince", "Entertain only"));
        oralComQuestions.add(new Question("Oral Com: Informative speech aims to?", "Educate", "Persuade only"));
        oralComQuestions.add(new Question("Oral Com: Debate requires?", "Evidence", "Opinions only"));
        oralComQuestions.add(new Question("Oral Com: Interview success needs?", "Preparation", "Guessing"));
        oralComQuestions.add(new Question("Oral Com: Communication barrier example?", "Noise", "Silence only"));
        oralComQuestions.add(new Question("Oral Com: Formal speech uses?", "Structured language", "Slang"));
        oralComQuestions.add(new Question("Oral Com: Informal speech uses?", "Casual words", "Technical terms only"));
        oralComQuestions.add(new Question("Oral Com: Oral report purpose?", "Share info", "Hide info"));
        oralComQuestions.add(new Question("Oral Com: Audience analysis helps?", "Adapt message", "Ignore listeners"));
        oralComQuestions.add(new Question("Oral Com: Communication channel example?", "Phone", "Silence only"));
        oralComQuestions.add(new Question("Oral Com: Persuasion technique?", "Logic", "Confusion"));
        oralComQuestions.add(new Question("Oral Com: Effective speaker shows?", "Confidence", "Nervousness"));

        // Pagbasa (20)
        pagbasaQuestions.add(new Question("Pagbasa: Layunin ng pagbasa?", "Pag-unawa", "Pagkalito"));
        pagbasaQuestions.add(new Question("Pagbasa: Kritikal na pagbasa?", "Masusing pagsusuri", "Pagsasaulo lamang"));
        pagbasaQuestions.add(new Question("Pagbasa: Skimming ay?", "Mabilisang pagbasa", "Mabagal na pagsusuri"));
        pagbasaQuestions.add(new Question("Pagbasa: Scanning ay?", "Paghahanap ng detalye", "Pagbuo ng nobela"));
        pagbasaQuestions.add(new Question("Pagbasa: Intensibong pagbasa?", "Masusing pag-aaral", "Pagsasaulo lamang"));
        pagbasaQuestions.add(new Question("Pagbasa: Ekstensibong pagbasa?", "Malawak na saklaw", "Limitado lamang"));
        pagbasaQuestions.add(new Question("Pagbasa: Tekstong deskriptibo?", "Naglalarawan", "Naguutos"));
        pagbasaQuestions.add(new Question("Pagbasa: Tekstong naratibo?", "Nagsasalaysay", "Naglalarawan lamang"));
        pagbasaQuestions.add(new Question("Pagbasa: Tekstong argumentatibo?", "Nanghihikayat", "Naglalarawan"));
        pagbasaQuestions.add(new Question("Pagbasa: Tekstong ekspositori?", "Nagpapaliwanag", "Nagsasalaysay"));
        pagbasaQuestions.add(new Question("Pagbasa: Pangunahing ideya?", "Sentral na paksa", "Maliit na detalye"));
        pagbasaQuestions.add(new Question("Pagbasa: Suportang detalye?", "Nagpapatibay", "Walang saysay"));
        pagbasaQuestions.add(new Question("Pagbasa: Konklusyon ay?", "Pagtatapos", "Simula"));
        pagbasaQuestions.add(new Question("Pagbasa: Tema ng akda?", "Pinakapaksa", "Maliit na detalye"));
        pagbasaQuestions.add(new Question("Pagbasa: Layunin ng may-akda?", "Magpaliwanag", "Magtago ng impormasyon"));
        pagbasaQuestions.add(new Question("Pagbasa: Kritikal na mambabasa?", "Mapanuri", "Walang pakialam"));
        pagbasaQuestions.add(new Question("Pagbasa: Pagbasa ng mapa?", "Pag-unawa sa lokasyon", "Pagbasa ng nobela"));
        pagbasaQuestions.add(new Question("Pagbasa: Pagbasa ng talumpati?", "Pag-unawa sa mensahe", "Pagkakabisado lang"));
        pagbasaQuestions.add(new Question("Pagbasa: Pagbasa ng tula?", "Pag-unawa sa damdamin", "Pagbilang ng salita"));
        pagbasaQuestions.add(new Question("Pagbasa: Pagbasa ng diyaryo?", "Pagkuha ng impormasyon", "Pagkakabisado lang"));
    }
        private void generateQuestion() {
        int subject = rand.nextInt(5); // 0=Math, 1=Research, 2=Science, 3=Oral Com, 4=Pagbasa
        Question q;

        switch (subject) {
            case 0: q = mathQuestions.get(rand.nextInt(mathQuestions.size())); break;
            case 1: q = researchQuestions.get(rand.nextInt(researchQuestions.size())); break;
            case 2: q = scienceQuestions.get(rand.nextInt(scienceQuestions.size())); break;
            case 3: q = oralComQuestions.get(rand.nextInt(oralComQuestions.size())); break;
            default: q = pagbasaQuestions.get(rand.nextInt(pagbasaQuestions.size())); break;
        }

        question = q.text;
        correctAns = q.correctAns;
        wrongAns = q.wrongAns;

        // ✅ Randomize positions: top or bottom
        if (rand.nextBoolean()) {
            correctBox.setLocation(correctBox.x, 200);
            wrongBox.setLocation(wrongBox.x, 400);
        } else {
            correctBox.setLocation(correctBox.x, 400);
            wrongBox.setLocation(wrongBox.x, 200);
        }
      private void generateQuestion() {
        int subject = rand.nextInt(5); // 0=Math, 1=Research, 2=Science, 3=Oral Com, 4=Pagbasa
        Question q;

        switch (subject) {
            case 0: q = mathQuestions.get(rand.nextInt(mathQuestions.size())); break;
            case 1: q = researchQuestions.get(rand.nextInt(researchQuestions.size())); break;
            case 2: q = scienceQuestions.get(rand.nextInt(scienceQuestions.size())); break;
            case 3: q = oralComQuestions.get(rand.nextInt(oralComQuestions.size())); break;
            default: q = pagbasaQuestions.get(rand.nextInt(pagbasaQuestions.size())); break;
        }

        question = q.text;
        correctAns = q.correctAns;
        wrongAns = q.wrongAns;

        // Randomize positions: top or bottom
        if (rand.nextBoolean()) {
            correctBox.setLocation(correctBox.x, 200);
            wrongBox.setLocation(wrongBox.x, 400);
        } else {
            correctBox.setLocation(correctBox.x, 400);
            wrongBox.setLocation(wrongBox.x, 200);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int frameWidth = getWidth();
        int frameHeight = getHeight();

        // Thick red border (visible hazard)
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(8));
        g2.drawRect(0, 0, frameWidth - 1, frameHeight - 1);

        // Game Over screen
        if (gameOver) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            String over = "GAME OVER!";
            String finalScore = "Final Score: " + score;
            FontMetrics fm = g.getFontMetrics();
            int overW = fm.stringWidth(over);
            int scoreW = fm.stringWidth(finalScore);
            g.drawString(over, (frameWidth - overW) / 2, frameHeight / 2 - 30);
            g.drawString(finalScore, (frameWidth - scoreW) / 2, frameHeight / 2 + 20);
            return;
        }

        // Centered question
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics fm = g.getFontMetrics();
        int qWidth = fm.stringWidth(question);
        g.drawString(question, (frameWidth - qWidth) / 2, 100);

        // Center answer boxes each frame
        int boxWidth = correctBox.width;
        int boxX = (frameWidth - boxWidth) / 2;
        correctBox.setLocation(boxX, correctBox.y);
        wrongBox.setLocation(boxX, wrongBox.y);

        // Draw answer boxes (green)
        g.setColor(Color.GREEN);
        g.fillRect(correctBox.x, correctBox.y, correctBox.width, correctBox.height);
        g.fillRect(wrongBox.x, wrongBox.y, wrongBox.width, wrongBox.height);

        // Draw answers centered inside boxes
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        FontMetrics afm = g.getFontMetrics();
        int cx = correctBox.x + (correctBox.width - afm.stringWidth(correctAns)) / 2;
        int wx = wrongBox.x + (wrongBox.width  - afm.stringWidth(wrongAns)) / 2;
        g.drawString(correctAns, cx, correctBox.y + 32);
        g.drawString(wrongAns, wx, wrongBox.y + 32);

        // Timer and score at bottom
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Time: " + timeLeft + "s", 20, frameHeight - 60);
        g.drawString("Score: " + score, 20, frameHeight - 30);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver) return;
        repaint();
    }

    private void endGame(String message) {
        gameOver = true;
        timer.stop();
        countdownTimer.stop();
        JOptionPane.showMessageDialog(this, message);
        restartButton.setVisible(true);
        repaint();
    }

    private void restartGame() {
        // Reset state
        timeLeft = 60;
        score = 0;
        gameOver = false;
        generateQuestion();

        // Resume timers
        timer.start();
        countdownTimer.start();

        restartButton.setVisible(false);
        repaint();
    }
}
