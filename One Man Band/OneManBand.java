import javax.swing.JFrame;	//JFrame
import java.awt.*;			//Dimension, Canvas
import java.util.*;
import java.awt.event.*;
import java.awt.image.BufferStrategy;

import javax.imageio.*;
import java.io.*;

import java.applet.Applet;
import java.applet.AudioClip;

public class OneManBand extends Canvas implements Runnable
{
	static final int WIDTH = 1500, HEIGHT = 940;
	static KeyInput skeleton = new KeyInput();
	static MouseInput mouse = new MouseInput();
	private Thread thread;

	private boolean running = false;

	static int time = 0;
	static int iframes = 0;
	static int health = 100;
	static int attempts = 0;
	static int kills = 0;
	static int stun = 0;

	static boolean start = false;
	static boolean combat = false;
	static boolean lose = false;
	static boolean win = false;
	static Boss closest;

	static Room current = null;

//	static Weapon triangle = new Weapon("Triangle",1,0,1,0,false,true);

	static ArrayList<Character> player = new ArrayList<Character>();
	static ArrayList<Boss> bosses= new ArrayList<Boss>();
	static ArrayList<Projectile> projectiles= new ArrayList<Projectile>();
	static ArrayList<Room> rooms = new ArrayList<Room>();

static ArrayList<Image> imagelist= new ArrayList<Image>();
Image play;

	static ArrayList<Weapon> arsenal = new ArrayList<Weapon>();


	public OneManBand()//Constructor
	{
		new Window(WIDTH,HEIGHT,"OneManBand",this);
		this.addKeyListener(skeleton);
		this.addMouseListener(mouse);
		requestFocus();
	}

	public synchronized void start()
	{
		try
		{
			play = ImageIO.read(getClass().getResource("player.png"));
			//imagelist.get(0) = itriangle;
		}
		catch(Exception e)
		{

		}
		thread = new Thread(this);
		thread.start();
		running = true;
	}

	public static void main(String args[]) throws IOException
	{
		Scanner s = new Scanner(new File("rooms.txt"));

		Character valatrum = new Character();
		player.add(valatrum);
		Room builder = new Room();
		for(int a = 0; a < 3; a++)
		{
			Room temp = new Room();
			while(file.hasNextLine())
			{
				String tempo = file.nextLine();
				if(tempo.equals("add"))
				{
					for(int a = 0; a < builder.size(); a++)
					{
						temp.add(builder.get(a));
					}
					rooms.add(builder);
					builder = new Room();
				}
				else
				{
					String[] tem = tempo.split(",");
					if(tem[0] == "platform")
					{
						builder.addPlatform(Integer.parseInt(tem[1]));
					}
				}
			}
		}
		new OneManBand();
	}

	public synchronized void stop()
	{
		try
		{
			thread.join();
			running=false;
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}

	public void run()
	{
		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 /amountOfTicks;
		double delta = 0;
		long timer = System.currentTimeMillis();
		int frames=0;
		while(running)
		{
			long now = System.nanoTime();
			delta += (now - lastTime) / ns;
			lastTime=now;
			while(delta>=1)
			{
				//tick
				delta--;
			}
			if(running)
				render();
			frames++;
			if(System.currentTimeMillis() - timer > 1000)
			{
				timer+=1000;
				System.out.println("FPS: "+frames);
				frames=0;
			}
		}
		stop();
	}

	public void render()
	{
		BufferStrategy bs = this.getBufferStrategy();
		if(bs == null)
		{
			this.createBufferStrategy(3);
			return;
		}
		Graphics g = bs.getDrawGraphics();

		skeleton.update();
		g.setColor(Color.BLACK);
		g.setFont(new Font("Monospaced",0,30));

		if(!start)
		{
			g.setColor(Color.BLACK);
			g.setFont(new Font("Monospaced",0,100));
			g.drawString("Boss Breaker",WIDTH/2-360,HEIGHT/4);
			g.setFont(new Font("Monospaced",0,30));
			g.drawString("Fight your way through my Gauntlet",WIDTH/2-360,HEIGHT/4+45);
			g.drawString("Defeat my champions to become the Boss Breaker!",WIDTH/2-342,HEIGHT/4+75);
			g.drawString("Press P to play",WIDTH/2-135,HEIGHT/2+90);
		}

		if(start)
		{
			//Add all the boss to bosses
			g.setColor(Color.BLACK);
			g.fillRect(0,0,WIDTH,HEIGHT);
			g.setColor(Color.WHITE);
			g.fillRect(100,100,WIDTH-200,HEIGHT-200);
			player.get(0).draw(g);
			g.setColor(Color.BLACK);
		}




		if(combat)
		{
			combat = true;
		MouseEvent e = mouse.get();
		if (e == null)
			{
				//player.melee = false;
				//player.bow = false;
			}
			else if(e.getButton() == 1)
			{
				System.out.println("melee");
				//player.melee = true;
				//player.bow = false;
			}
			else if (e.getButton() == 3)
			{
				System.out.println("bow");
				//player.bow = false;
				//player.melee = false;
			}

			if(health <= 0)
			{
				//Sound.DEFEAT.play();
				lose = true;
				combat = false;


				//reset bosses here or they will be broken
				/*for(int a = 0; a < bosses.size(); a++)
				{
					bosses.get(a).setup();
					bosses.remove(a);
					a--;
				}*/

				return;
			}

			time++;

			//Bullet collisions
			for(int a = 0; a < projectiles.size(); a++)
			{
				/*if(projectiles.get(a) == null)
				{
					break;
				}*/
				projectiles.get(a).draw(g);

				//Bullet hits
				if(projectiles.get(a).collide(projectiles.get(a).target))
				{
					projectiles.get(a).target.health-=projectiles.get(a).damage;
					projectiles.remove(a);
					a--;
				}
			}

			//Contact Damage
			for(int a = 0; a < bosses.size(); a++)
			{
				if(bosses.get(a).collide(player.get(0)) && 0 != iframes)
				{
					if(player.get(0) instanceof Character)
					{
						if(player.get(0).parry)
						{
							player.get(0).parry = false;
							continue;
						}
						else
						{
health-=bosses.get(a).damage;
stun = time+40;
							iframes = time+30;
						}

					}
				}
			}




			//Enemy defeat
			if(bosses.get(kills).health <= 0 && bosses.get(kills).phase <= 0)
			{
				kills++;
			}
			bosses.get(kills).draw(g);
			if(kills >= bosses.size()-1)
			{
				win = true;
				combat = false;
				Sound.VICTORY.play();
			}
			else
			{
				//Sound.SURVIVED.play();
				combat = false;
				kills++;
			}

			//Speedup system
			//try{Thread.sleep(5);}catch(Exception e){}
		}

		if(lose)
		{
			g.setColor(Color.DARK_GRAY);
			g.fillRect(0,0,WIDTH,HEIGHT);
			g.setFont(new Font("Monospaced",0,30));
			g.setColor(Color.WHITE);
			g.drawString("You've failed your performance!",WIDTH/2-279,HEIGHT/2-30);
			g.drawString("You beat the bosses.",WIDTH/2-162,HEIGHT/2);
			g.drawString("This is year " + attempts + " of you trying to win the Battle of the Bands.",WIDTH/2-549,HEIGHT/2+30);
			g.drawString("Press P to tune your Weapons and try again.",WIDTH/2-423,HEIGHT/2+90);
			g.drawString("Press X to give up your dream of being the One Man Band.",WIDTH/2-504,HEIGHT/2+120);
		}

		if(win)
		{
			g.setColor(Color.DARK_GRAY);
			g.fillRect(0,0,WIDTH,HEIGHT);
			g.setFont(new Font("Monospaced",0,30));
			g.setColor(Color.WHITE);
			g.drawString("You've won the Battle of the Bands!",WIDTH/2-315,HEIGHT/2-30);
			g.drawString("You beat " + bosses + " bands.",WIDTH/2-162,HEIGHT/2+30);
			g.drawString("It took you " + attempts + " years to win the Battle of the Bands.",WIDTH/2-459,HEIGHT/2+60);
			g.drawString("Press X to retire in peace as the One Man Band.",WIDTH/2-423,HEIGHT/2+90);
		}
		//Timer based activities
		if(System.currentTimeMillis()%30==0)
		{
			time++;
		}
		g.dispose();
		bs.show();
	}

	public static int closestBoss()
	{
		int index = -1;
		int lowest = 10000;
		if(OneManBand.bosses.size() == 0)
		{
			return -1;
		}
		for(int a = 0; a < OneManBand.bosses.size(); a++)
		{
			if(OneManBand.bosses.get(a).diff() <= lowest)
			{
				index = a;
				lowest = OneManBand.bosses.get(a).diff();
			}
		}
		return index;
	}


}

class Window extends Canvas
{
	public Window(int w, int h, String s, OneManBand game)
	{
		JFrame frame = new JFrame(s);
		frame.setPreferredSize(new Dimension(w,h));
		frame.setMinimumSize(new Dimension(w,h));
		frame.setMaximumSize(new Dimension(w,h));
		frame.setResizable(true);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(game);
		frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
		frame.setUndecorated(true);
		frame.setVisible(true);
		game.start();
	}
}


class Thing
{
	int x,y,w,h,r,g,b;
	double dx,dy;
	Color color;

	public Thing()
	{
		r = (int)(Math.random()*156+100);
		g = (int)(Math.random()*156+100);
		b = (int)(Math.random()*156+100);
		color = new Color(r,g,b);
	}
	public Thing(int px, int py, int pw, int ph)
	{
		x = px;
		y = py;
		w = pw;
		h = ph;
	}

	public boolean collide(Thing other)
	{
		if(this.x+this.w>other.x && this.y+this.h>other.y && this.x<other.x+other.w && this.y<other.y+other.h)
		{
			return true;
		}
		return false;
	}

	public int collide2(Thing other)
	{
		if(other.collision(x+w/3, y+h) || other.collision(x+w-w/3, y+h))
		{
			return 2;
			//Top of character
		}
		if(other.collision(x+w, y+h/3) || other.collision(x+w, y+h-h/3))
		{
			return 4;
			//Left side
		}
		if(other.collision(x, y+h/3) || other.collision(x, y+h-h/3))
		{
			return 3;
			//Right side of character
		}
		if(other.collision(x+w/3, y) || other.collision(x+w-w/3, y))
		{
			return 1;
			//Bottom of character
		}

		return 0;
		//other checks v2 tops, sides, and bottom and does stuff based on it
		//other engulfs this's points
	}

	public boolean collision(int Ox, int Oy)
	{
		//player calls v2
		if(this.x+this.w > Ox && this.y+this.h > Oy && this.x < Ox && this.y < Oy)
		{
			return true;
		}
		return false;
	}

	public void draw(Graphics g)
	{
	}

	public void reset()
	{

	}
}

class Character extends Thing
{
	boolean collide, dash, parry, melee, bow;
	boolean right;
	double slots;
	double speed;
	int jumps;

	public Character()
	{

		super();
		slots = 0;
		w=54;
		h=93;
		y = OneManBand.HEIGHT/2-h/2;
		x = OneManBand.WIDTH/2-w/2;
		collide = false;
		speed = 5;
		jumps = 2;
		dash = false;
		right = true; //false is left
	}

	public void reset()
	{
		y = OneManBand.HEIGHT/2;
		x = OneManBand.WIDTH/2;
		collide = false;
		dy = 0;
		dx = 0;
		dash = false;
		parry = false;
	}

	public void draw(Graphics g)
	{
		/*if(parry)
		{
			g.setColor(Color.GREEN);
		}
		else
		{
			g.setColor(Color.BLUE);
		}

		//g.fillRect(x,y,w,h);
		g.drawImage(OneManBand.play,x-23,y-3,100,100,null);
		g.drawString(OneManBand.health + " / " + 100, x, y-20);
		if(OneManBand.stun != 0)
		{
			OneManBand.stun-=1;
			return;
		}
		if(parry)
{
	if(OneManBand.time > OneManBand.iframes)
	{
		parry = false;
}
	return;
}
		if(dash)
		{
			if(!right)
			{
				dx=-15;
			}
			else
			{
				dx=15;
			}
			if(OneManBand.iframes<=0)
			{

				dx=0;
			}
			dash = false;
			return;
		}


		if(OneManBand.skeleton.right)
		{
			if(dx < 10)
			{
				dx++;
			}
			right  = true;
		}
		if(OneManBand.skeleton.left)
		{
			if(dx > -10)
			{
				dx--;
			}
			right = false;
		}
		if(!OneManBand.skeleton.left && !OneManBand.skeleton.right)
		{
			if(dx>0)
			{
				dx--;
			}
			if(dx<0)
			{
				dx++;
			}
		}
		if(!OneManBand.skeleton.down && !collide)
		{
			if(dy < 3)
			{
				dy+=0.75;
			}
			if(dy > 3)
			{
				dy-=0.75;
			}
		}



		move();
	}

	public void move()
	{
		x = (int)(x+dx);
		y = (int)(y+dy);
		if(x <= 100)
		{
			x = 100;
		}
		if(x >= OneManBand.WIDTH-w-100)
		{
			x = OneManBand.WIDTH-w-100;
		}
		if(y <= 100)
		{
			y = 100;
		}
		if(y >= OneManBand.HEIGHT-h-100)
		{
			y = OneManBand.HEIGHT-h-100;
jumps = 2;
		}

		/*for(int a = 1; a < OneManBand.bosses.size(); a++)
		{
			Boss temp = OneManBand.bosses.get(a);
			if(temp.dx < 0)
			{
				temp.dx-=dx;
			}
			if(temp.dy < 0)
			{
				temp.dy-=dy;
			}
			if(temp.dx > 0)
			{
				temp.dx+=dx;
			}
			if(temp.dy > 0)
			{
				temp.dy+=dy;
			}
		}*/
	}
}

class Boss extends Thing
{
	int maxh;
	int health;
	int damage;
	int speed;
	int phase;

	public Boss(int he, int dam, int v, int s, int sp)
	{
		super();
		x=y=0;
		health = he;
		maxh = he;
		w=h=(20+((int)(Math.sqrt(maxh)*maxh/6)));
		damage = dam;
		speed = s;
		setup();
	}

	public void setup()
	{
		health = maxh;
	}

	public void draw(Graphics g)
	{
		g.setColor(Color.RED);
		g.fillRect(x,y,w,h);
		g.setColor(Color.BLACK);
		g.setFont(new Font("Monospaced",0,20));
		g.drawString(health + " / " + maxh, x, y-20);
		move();
	}

	public void move()
	{

	}

	int diff()
	{
		Character valatrum = OneManBand.player.get(0);
		int diffx = valatrum.x - this.x;
		int diffy = valatrum.y - this.y;
		int diffdist = Math.abs(diffx) + Math.abs(diffy);
		return diffdist;
	}
}

class Weapon
{
	String name;
	int damage;
	int cooldown;
	int rank;

	public Weapon(String s, int d, int c, int r, int p)
	{
		name = s;
		damage = d;
		cooldown = c;
		rank = r;
	}
}

class Projectile extends Thing
{
	int damage;
	Boss target;

	public Projectile(Boss t, int d)
	{
		damage = d;
		target = t;
		x=OneManBand.player.get(0).x;
		y=OneManBand.player.get(0).y;
	}

	void move()
	{

	}

	public void draw(Graphics g)
	{
		//g.drawImage(OneManBand.asteroid,x,y,w,h,null);
		g.setColor(Color.GREEN);
		g.fillRect(x,y,w,h);
		move();
	}
}

class KeyInput implements KeyListener
{
	private boolean[] keys = new boolean[1200];
	public boolean up,down,left,right,space,q,p,m,n,x,l,f,i,e,g,k,j;

	public void update()
	{
		up = keys[KeyEvent.VK_W];
		down = keys[KeyEvent.VK_S];
		left = keys[KeyEvent.VK_A];
		right = keys[KeyEvent.VK_D];
		space = keys[KeyEvent.VK_SPACE];
		q = keys[KeyEvent.VK_Q];
		p = keys[KeyEvent.VK_P];
		m = keys[KeyEvent.VK_M];
		n = keys[KeyEvent.VK_N];

		x = keys[KeyEvent.VK_X];
		i = keys[KeyEvent.VK_I];

		e = keys[KeyEvent.VK_E];
		l = keys[KeyEvent.VK_L];
		k = keys[KeyEvent.VK_K];

		j = keys[KeyEvent.VK_J];
		f = keys[KeyEvent.VK_F];
	}

	public void keyPressed(KeyEvent event)
	{
		keys[event.getKeyCode()] = true;
		update();
		if(x)
		{
			System.exit(0);
		}

		if(p)
		{
			if(OneManBand.lose)
			{
				OneManBand.start = true;
				OneManBand.lose = false;
				OneManBand.combat = false;
				OneManBand.attempts++;
				OneManBand.time = 0;
				OneManBand.health = 100;
			}
			if(!OneManBand.start)
			{
				OneManBand.start = true;
				OneManBand.attempts++;
			}
		}

		if(OneManBand.start)
		{
			/*if(n)
			{
				if(!OneManBand.shopping && !OneManBand.inventory)
				{
					if(OneManBand.arsenal.size() != 0)
					{
						OneManBand.combat = true;
						OneManBand.iframes = 0;
						OneManBand.time = 0;
					}
				}
			}*/
		}
	}
	public void keyReleased(KeyEvent e)
	{
		if(OneManBand.skeleton.space && OneManBand.player.get(0).jumps > 0 || OneManBand.skeleton.up && OneManBand.player.get(0).jumps > 0)
		{
			OneManBand.player.get(0).dy=-15;
			OneManBand.player.get(0).jumps--;
			//Sound.JUMP.play();
		}

		if(OneManBand.skeleton.q)
		{

			OneManBand.player.get(0).dash = true;
			OneManBand.iframes = OneManBand.time+10;
		}
		if (OneManBand.skeleton.f)
		{
			OneManBand.player.get(0).parry = true;
			OneManBand.iframes = OneManBand.time+10;
		}

		keys[e.getKeyCode()] = false;
	}
	public void keyTyped(KeyEvent e)
	{
	}
}

class MouseInput extends MouseAdapter
{
	public MouseEvent event;
	public int x, y;

	public MouseInput()
	{
		super();
		event = null;
		x=y=0;
	}

	public void mousePressed(MouseEvent e)
	{
		event = e;
		/*if(OneManBand.combat)
		{
			for(int a = 0; a < OneManBand.arsenal.size(); a++)
			{
				if(OneManBand.arsenal.get(a).clicker == true)
				{
					OneManBand.closest = OneManBand.bosses.get(OneManBand.closestBoss());
					OneManBand.projectiles.add(new Projectile(OneManBand.closest,OneManBand.arsenal.get(a).damage));
				}
			}
		}*/
		/*x=e.getX();
		y=e.getY();*/
	}

	public void mouseReleased(MouseEvent e)
	{

	}
	public void mouseClicked(MouseEvent e)
	{
		event = e;
	}
	public MouseEvent get()
	{
		MouseEvent t = event;
		event = null;
		return t;
	}
}

class Sound
{
	public static final AudioClip VICTORY = Applet.newAudioClip(Sound.class.getResource("victory.wav"));
}

class Room<E extends Comparable <E>>
{
}
