package the.lost.campus;
import the.lost.campus.NewClass;




import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class GAMESAMPLE extends JFrame {
    public GAMESAMPLE() {
        super("2D Educational Decision Game");
        setSize(1370, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        String username = JOptionPane.showInputDialog(this, "Enter your username:");
        String[] subjects = {"Math", "Research", "Science", "Oral Communication", "Pagbasa"};
String subject = (String) JOptionPane.showInputDialog(
        this,
        "Choose your subject:",
        "Subject Selection",
        JOptionPane.QUESTION_MESSAGE,
        null,
        subjects,
        subjects[0]
);

GamePanel panel = new GamePanel(username, subject);
setContentPane(panel);

        setContentPane(panel);

        setLocationRelativeTo(null);
        setVisible(true);

        JOptionPane.showMessageDialog(this, "If you got the wrong answer your timer -3 seconds!");
        JOptionPane.showMessageDialog(this, "Avoid obstacles (-5 seconds). Good Luck!");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GAMESAMPLE::new);
    }
}


// Question class
class Question {
    String text;
    String correctAns;
    String wrongAns;

    Question(String text, String correctAns, String wrongAns) {
        this.text = text;
        this.correctAns = correctAns;
        this.wrongAns = wrongAns;
    }
}

// Obstacle class
class MovingObstacle {
    Rectangle rect;
    boolean horizontal; // true = moves left/right, false = moves up/down
    int speed;

    MovingObstacle(int x, int y, int w, int h, boolean horizontal, int speed) {
        rect = new Rectangle(x, y, w, h);
        this.horizontal = horizontal;
        this.speed = speed;
    }

    void move(int panelWidth, int panelHeight) {
        if (horizontal) {
            rect.x += speed;
            if (rect.x > panelWidth) rect.x = -rect.width;
            if (rect.x + rect.width < 0) rect.x = panelWidth;
        } else {
            rect.y += speed;
            if (rect.y > panelHeight) rect.y = -rect.height;
            if (rect.y + rect.height < 0) rect.y = panelHeight;
        }
    }
}

// ✅ PowerUp is now its own class
class PowerUp {
    Rectangle rect;
    String type; // "star", "clock", "shield"
    int duration; // how long effect lasts (frames)

    PowerUp(int x, int y, int w, int h, String type, int duration) {
        rect = new Rectangle(x, y, w, h);
        this.type = type;
        this.duration = duration;
    }
}



class GamePanel extends JPanel implements ActionListener {
    // Timers
    private final Timer timer;
    private final Timer countdownTimer;
    private String timeBonusMessage = "";   // shows (+3s) briefly
private int bonusDisplayCounter = 0;    // counts frames to hide message
private String chosenSubject = "";  // subject selected by player

private int questionsAnswered = 0;   // count how many questions answered
private int level = 1;               // current level

    // Player
    private int playerX = 600, playerY = 500;
    private final int playerSize = 40;
    private boolean upPressed, downPressed, leftPressed, rightPressed;

    private Image bgImage;

    // Q&A
    private String question;
    private String correctAns, wrongAns;
    private Rectangle correctBox = new Rectangle(0, 200, 200, 50);
    private Rectangle wrongBox   = new Rectangle(0, 400, 200, 50);
private int totalQuestions = 0; // total for chosen subject
private final JButton homeButton = new JButton("Home");

    private final Random rand = new Random();
private Image playerImage;
// Add this inside GamePanel class
// Overloaded version with title
// Simple message
private void showMessage(String msg) {
    countdownTimer.stop();
    timer.stop();
    JOptionPane.showMessageDialog(this, msg);
    countdownTimer.start();
    timer.start();
}

// Message with title
private void showMessage(String msg, String title) {
    countdownTimer.stop();
    timer.stop();
    JOptionPane.showMessageDialog(this, msg, title, JOptionPane.INFORMATION_MESSAGE);
    countdownTimer.start();
    timer.start();
}


    // Obstacles
  private java.util.List<MovingObstacle> obstacles = new ArrayList<>();

    private int obstacleSpeedX = 3;
private int obstacleSpeedY = 2;


    // Moving answers
    private int answerBoxSpeed = 2;
    private boolean moveRight = true;
    
private int combo = 0; // current combo streak
private int maxCombo = 0; // track highest combo achieved

private java.util.List<Badge> earnedBadges = new ArrayList<>();

private boolean hasBadge(String name) {
    for (Badge b : earnedBadges) {
        if (b.name.equals(name)) return true;
    }
    return false;
}

    // State
    private int timeLeft = 60;
    private int score = 0;
    private boolean gameOver = false;

    // UI
    private final JButton restartButton = new JButton("Restart");
    private final String username;

    // Question pools
    private final java.util.List<Question> mathQuestions = new ArrayList<>();
    private final java.util.List<Question> researchQuestions = new ArrayList<>();
    private final java.util.List<Question> scienceQuestions = new ArrayList<>();
    private final java.util.List<Question> oralComQuestions = new ArrayList<>();
    private final java.util.List<Question> pagbasaQuestions = new ArrayList<>();

   
private java.util.List<PowerUp> powerUps = new ArrayList<>();

// Timers for active effects
private int shieldTimer = 0;
private int timeBoostTimer = 0;
private int scoreBoostTimer = 0;

   public GamePanel(String username, String subject) {
    this.username = username;
    this.chosenSubject = subject;
    setBackground(Color.WHITE);
    setFocusable(true);



   playerImage = new ImageIcon(getClass().getResource("/the/lost/campus/Player1.png")).getImage();


    switch (chosenSubject) {
    case "Math": totalQuestions = mathQuestions.size(); break;
    case "Research": totalQuestions = researchQuestions.size(); break;
    case "Science": totalQuestions = scienceQuestions.size(); break;
    case "Oral Communication": totalQuestions = oralComQuestions.size(); break;
    default: totalQuestions = pagbasaQuestions.size(); break;
}
    switch (chosenSubject) {
        case "Math":
            bgImage = new ImageIcon(getClass().getResource("/the/lost/campus/Math.png")).getImage();
            break;
        case "Science":
            bgImage = new ImageIcon(getClass().getResource("/the/lost/campus/PhySci.jpg")).getImage();
            break;
        case "Oral Communication":
            bgImage = new ImageIcon(getClass().getResource("/the/lost/campus/OralCom..jpg")).getImage();
            break;
        case "Research":
            bgImage = new ImageIcon(getClass().getResource("/the/lost/campus/Research.jpg")).getImage();
            break;
        default:
            bgImage = new ImageIcon(getClass().getResource("/the/lost/campus/Pagbasa.png")).getImage();
            break;
    }


    

       obstacles.add(new MovingObstacle(300, 300, 60, 60, true, 3));   // horizontal
obstacles.add(new MovingObstacle(800, 200, 80, 80, true, 2));   // horizontal
obstacles.add(new MovingObstacle(500, 100, 60, 60, false, 3));  // vertical
obstacles.add(new MovingObstacle(200, 400, 80, 80, false, 2));  // vertical


       // Key listener (WASD)
addKeyListener(new KeyAdapter() {
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_A:
                leftPressed = true;
                break;
            case KeyEvent.VK_D:
                rightPressed = true;
                break;
            case KeyEvent.VK_W:
                upPressed = true;
                break;
            case KeyEvent.VK_S:
                downPressed = true;
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_A:
                leftPressed = false;
                break;
            case KeyEvent.VK_D:
                rightPressed = false;
                break;
            case KeyEvent.VK_W:
                upPressed = false;
                break;
            case KeyEvent.VK_S:
                downPressed = false;
                break;
        }
    }
});


        // Load questions
        loadQuestions();
        generatesQuestion();

        // Game loop timer
        timer = new Timer(16, this); // ~60 FPS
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

// Home button (same size, placed below Restart)
homeButton.setBounds(20, 70, 120, 40);
homeButton.setVisible(true);
homeButton.addActionListener(e -> goHome());
add(homeButton);

    }

  private void goHome() {
   
      
          this.setVisible(false);
     HomePage3 nextPanel = new HomePage3();
     nextPanel.setVisible(true);
    }
            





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
    class Badge {
    String name;
    String description;

    Badge(String name, String description) {
        this.name = name;
        this.description = description;
    }
}

// Add this class in your file (e.g., after Question class)
class MovingObstacle {
    Rectangle rect;
    boolean horizontal; // true = moves left/right, false = moves up/down
    int speed;

    MovingObstacle(int x, int y, int w, int h, boolean horizontal, int speed) {
        rect = new Rectangle(x, y, w, h);
        this.horizontal = horizontal;
        this.speed = speed;
    }
    class PowerUp {
    Rectangle rect;
    String type; // "star", "clock", "shield"

    PowerUp(int x, int y, int w, int h, String type) {
        rect = new Rectangle(x, y, w, h);
        this.type = type;
    }
}


    void move(int panelWidth, int panelHeight) {
        if (horizontal) {
            rect.x += speed;
            if (rect.x > panelWidth) rect.x = -rect.width;
            if (rect.x + rect.width < 0) rect.x = panelWidth;
        } else {
            rect.y += speed;
            if (rect.y > panelHeight) rect.y = -rect.height;
            if (rect.y + rect.height < 0) rect.y = panelHeight;
        }
    }
}

   private void generatesQuestion() {
    Question q;

    switch (chosenSubject) {
        case "Math":
            q = mathQuestions.get(rand.nextInt(mathQuestions.size()));
            break;
        case "Research":
            q = researchQuestions.get(rand.nextInt(researchQuestions.size()));
            break;
        case "Science":
            q = scienceQuestions.get(rand.nextInt(scienceQuestions.size()));
            break;
        case "Oral Communication":
            q = oralComQuestions.get(rand.nextInt(oralComQuestions.size()));
            break;
        default: // Pagbasa
            q = pagbasaQuestions.get(rand.nextInt(pagbasaQuestions.size()));
            break;
    }

    question = q.text;
    correctAns = q.correctAns;
    wrongAns = q.wrongAns;

    // Randomize vertical positions
    if (rand.nextBoolean()) {
        correctBox.setLocation(correctBox.x, 200);
        wrongBox.setLocation(wrongBox.x, 400);
    } else {
        correctBox.setLocation(correctBox.x, 400);
        wrongBox.setLocation(wrongBox.x, 200);
    }

    // Reset horizontal position
    int boxWidth = correctBox.width;
    int boxX = (getWidth() - boxWidth) / 2;
    correctBox.setLocation(boxX, correctBox.y);
    wrongBox.setLocation(boxX, wrongBox.y);
}


 @Override
public void actionPerformed(ActionEvent e) {
    if (gameOver) return;

    // Smooth player movement
    int speed = 5;
    if (leftPressed) playerX -= speed;
    if (rightPressed) playerX += speed;
    if (upPressed) playerY -= speed;
    if (downPressed) playerY += speed;

    Rectangle playerBox = new Rectangle(playerX, playerY, playerSize, playerSize);

  // 🔴 Check collision with red border
if (playerX <= 0 || playerY <= 0 ||
    playerX + playerSize >= getWidth() ||
    playerY + playerSize >= getHeight()) {
    resetMovement();
    endGame("You touched the red border! Game Over! Final Score: " + score);
    return;
}
// After handling a correct answer
if (combo >= 10 && !hasBadge("Combo Master")) {
    earnedBadges.add(new Badge("Combo Master", "Reached a 10 combo streak!"));
   showMessage("🏅 Badge Unlocked: Combo Master!", "Badge Earned");

}


    // ... rest of collisions and movement ...
// Power-up collision
// Power-up collision
for (int i = 0; i < powerUps.size(); i++) {
    PowerUp pu = powerUps.get(i);
    if (playerBox.intersects(pu.rect)) {
        switch (pu.type) {
            case "star":
                scoreBoostTimer = pu.duration; // activate score boost
              showMessage("⭐ Score Boost Active!", "Power‑Up");
                break;
            case "clock":
                timeBoostTimer = pu.duration; // activate time boost
                showMessage("⏰ Time Boost Active!", "Power‑Up");
                break;
            case "shield":
                shieldTimer = pu.duration; // activate shield
                showMessage("🛡 Shield Active!", "Power‑Up");
                break;
        }
        powerUps.remove(i);
        resetMovement(); // ✅ stop movement after pickup
        break;
    }
}

// Countdown active timers
if (shieldTimer > 0) shieldTimer--;
if (timeBoostTimer > 0) timeBoostTimer--;
if (scoreBoostTimer > 0) scoreBoostTimer--;



   if (playerBox.intersects(correctBox)) {
   showMessage("Correct! 🎉 You gained points and time!", "Answer Result");

    // ✅ Apply score boost if active
    score += (scoreBoostTimer > 0 ? 20 : 10);
    // ✅ Apply time boost if active
    timeLeft += (timeBoostTimer > 0 ? 5 : 3);

    combo++;
    if (combo > maxCombo) maxCombo = combo;

    timeBonusMessage = "(+3s)";
    bonusDisplayCounter = 60;

    questionsAnswered++;
    checkLevelUp();
    generatesQuestion();
    resetPlayer();
    resetMovement();



} else if (playerBox.intersects(wrongBox)) {
   showMessage("Wrong ❌ You lost 3 seconds!", "Answer Result");


    timeLeft -= 3;

    // ❌ Combo resets
    combo = 0;

    questionsAnswered++;
    checkLevelUp();
    if (timeLeft <= 0) {
        endGame("Game Over! Final Score: " + score);
        return;
    }
    generatesQuestion();
    resetPlayer();
    resetMovement();
}

  // ✅ Collision + movement for obstacles
for (MovingObstacle obs : obstacles) {
    obs.move(getWidth(), getHeight());

    // ✅ Only damage if shield is not active
    if (shieldTimer == 0 && playerBox.intersects(obs.rect)) {
        timeLeft -= 5;
        showMessage("Ouch! you hit an obstacle", "");
        resetPlayer();
        resetMovement();
        break;
    }
}
// ✅ Countdown active timers
if (shieldTimer > 0) shieldTimer--;
if (timeBoostTimer > 0) timeBoostTimer--;
if (scoreBoostTimer > 0) scoreBoostTimer--;


if (respawnInvincibility > 0) respawnInvincibility--; // countdown shield

    // ✅ Move answer boxes (opposite directions, bounce)
    if (moveRight) {
        correctBox.x += answerBoxSpeed;
        wrongBox.x -= answerBoxSpeed;
    } else {
        correctBox.x -= answerBoxSpeed;
        wrongBox.x += answerBoxSpeed;
    }
    if (correctBox.x < 100 || correctBox.x > getWidth() - 300) {
        moveRight = !moveRight;
    }
    if (bonusDisplayCounter > 0) {
    bonusDisplayCounter--;
    if (bonusDisplayCounter == 0) {
        timeBonusMessage = ""; // clear message
    }
}


    repaint();
}

   @Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    // Draw background image first
    if (bgImage != null) {
        g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
    } else {
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    // ... then draw obstacles, HUD, question, etc.


        int frameWidth = getWidth();
    int frameHeight = getHeight();
 

g.setColor(Color.RED);
for (MovingObstacle obs : obstacles) {
    g.fillRect(obs.rect.x, obs.rect.y, obs.rect.width, obs.rect.height);
}





        // Border
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(8));
        g2.drawRect(0, 0, frameWidth - 1, frameHeight - 1);

       
// HUD
g.setFont(new Font("Arial", Font.BOLD, 18));
g.setColor(Color.BLACK);
g.drawString("Level: " + level, 20, frameHeight - 120);
g.drawString("Progress: " + questionsAnswered + "/" + totalQuestions, 20, frameHeight - 90);
g.drawString("Time: " + timeLeft + "s " + timeBonusMessage, 20, frameHeight - 60);
g.drawString("Score: " + score, 20, frameHeight - 30);

// ✅ Show active power-up timers
g.setColor(Color.ORANGE);
g.drawString("Shield: " + shieldTimer/60 + "s", frameWidth - 200, frameHeight - 120);

g.setColor(Color.CYAN);
g.drawString("Time Boost: " + timeBoostTimer/60 + "s", frameWidth - 200, frameHeight - 90);

g.setColor(Color.YELLOW);
g.drawString("Score Boost: " + scoreBoostTimer/60 + "s", frameWidth - 200, frameHeight - 60);

// ✅ Show combo
g.setColor(Color.BLUE);
g.drawString("Combo: " + combo, frameWidth - 150, 40);
g.setColor(Color.MAGENTA);
g.drawString("Max Combo: " + maxCombo, frameWidth - 200, 70);


        // Question
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics fm = g.getFontMetrics();
        int qWidth = fm.stringWidth(question);
        g.drawString(question, (frameWidth - qWidth) / 2, 100);

        // Answer boxes (center horizontally each frame)
        int boxWidth = correctBox.width;
        int boxX = (frameWidth - boxWidth) / 2;
        correctBox.setLocation(boxX, correctBox.y);
        wrongBox.setLocation(boxX, wrongBox.y);

        g.setColor(Color.GREEN);
        g.fillRect(correctBox.x, correctBox.y, correctBox.width, correctBox.height);
        g.fillRect(wrongBox.x, wrongBox.y, wrongBox.width, wrongBox.height);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        FontMetrics afm = g.getFontMetrics();
        int cx = correctBox.x + (correctBox.width - afm.stringWidth(correctAns)) / 2;
        int wx = wrongBox.x + (wrongBox.width - afm.stringWidth(wrongAns)) / 2;
        g.drawString(correctAns, cx, correctBox.y + 32);
        g.drawString(wrongAns, wx, wrongBox.y + 32);

        Graphics2D g2d = (Graphics2D) g;
g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                     RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

// Player sprite
g2d.drawImage(playerImage, playerX, playerY, playerSize, playerSize, this);

     for (PowerUp pu : powerUps) {
    switch (pu.type) {
        case "star":
            g.setColor(Color.YELLOW);
            break;
        case "clock":
            g.setColor(Color.CYAN);
            break;
        case "shield":
            g.setColor(Color.ORANGE);
            break;
    }
    g.fillOval(pu.rect.x, pu.rect.y, pu.rect.width, pu.rect.height);
}

        

    }

    private void endGame(String message) {
        gameOver = true;
        timer.stop();
        countdownTimer.stop();
        NewClass.saveScore(username, score);
        String leaderboard = NewClass.getLeaderboard();
        JOptionPane.showMessageDialog(this, message + "\n\n" + leaderboard);
        restartButton.setVisible(true);
        repaint();
        StringBuilder badgeList = new StringBuilder("Badges Earned:\n");
for (Badge b : earnedBadges) {
    badgeList.append("🏅 ").append(b.name).append(" - ").append(b.description).append("\n");
}

JOptionPane.showMessageDialog(this, message + "\n\n" + badgeList.toString());

    }

   private void restartGame() {
    timeLeft = 60;
    score = 0;
    level = 1;              // ✅ reset level back to 1
    questionsAnswered = 0;  // ✅ reset question counter
    gameOver = false;

    generatesQuestion();
    resetPlayer();       // put player in safe spot
    resetMovement();     // stop movement keys
    timer.start();
    countdownTimer.start();
    restartButton.setVisible(false);
    repaint();
}

private int respawnInvincibility = 0; // add this field at the top with other state variables

private void resetPlayer() {
    int safeX = getWidth() / 2 - playerSize / 2;
    int safeY = getHeight() - 150;
    Rectangle newPos = new Rectangle(safeX, safeY, playerSize, playerSize);

    // Keep shifting until not colliding with any obstacle
    boolean collision;
    do {
        collision = false;
        for (MovingObstacle obs : obstacles) {
            if (newPos.intersects(obs.rect)) {
                collision = true;
                safeY -= 100; // move player up by 100 pixels
                newPos.setLocation(safeX, safeY);
                break;
            }
        }
    } while (collision);

    playerX = safeX;
    playerY = safeY;
    respawnInvincibility = 60; // ~1 second invincibility
}



// ✅ Reset movement flags so player stops moving
private void resetMovement() {
    upPressed = false;
    downPressed = false;
    leftPressed = false;
    rightPressed = false;
}
private void spawnPowerUps(int count) {
    for (int i = 0; i < count; i++) {
        int x = rand.nextInt(getWidth() - 50);
        int y = rand.nextInt(getHeight() - 200);
        String[] types = {"star", "clock", "shield"};
        String type = types[rand.nextInt(types.length)];

        int duration = 300; // ~5 seconds at 60 FPS
        powerUps.add(new PowerUp(x, y, 40, 40, type, duration));
    }
}

private void checkLevelUp() {
    // Example: every 5 questions, increase level
    if (questionsAnswered > 0 && questionsAnswered % 5 == 0) {
        level++;

        // Make obstacles faster
        for (MovingObstacle obs : obstacles) {
            obs.speed += 1;
        }

        // Add a new obstacle for extra challenge
        obstacles.add(new MovingObstacle(rand.nextInt(getWidth()), rand.nextInt(getHeight()), 60, 60, rand.nextBoolean(), 2 + level));

        // Show level‑up message with title
        showMessage("Correct 🎉 Level " + level + "! Obstacles are faster and more appear!", "Level Up!");
    }
}

}