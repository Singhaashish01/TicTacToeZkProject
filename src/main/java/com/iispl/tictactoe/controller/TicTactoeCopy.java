

	package com.iispl.tictactoe.controller;

	import java.util.ArrayList;

	import org.zkoss.zk.ui.Sessions;
	import org.zkoss.zk.ui.event.Event;
	import org.zkoss.zk.ui.event.EventListener;
	import org.zkoss.zk.ui.event.EventQueue;
	import org.zkoss.zk.ui.event.EventQueues;
	import org.zkoss.zk.ui.select.SelectorComposer;
	import org.zkoss.zk.ui.select.annotation.Listen;
	import org.zkoss.zk.ui.select.annotation.Wire;
	import org.zkoss.zul.Button;
	import org.zkoss.zul.Intbox;
	import org.zkoss.zul.Messagebox;
	import org.zkoss.zul.Vbox;
	import org.zkoss.zul.Window;

	public class TicTactoeCopy extends SelectorComposer<Window>{
		
		private static final long serialVersionUID = -7759133573890284024L;

	    @Wire
	    private Button b00, b01, b02, b10, b11, b12, b20, b21, b22;
	    
	    @Wire
	    private Intbox passcode;
	    
	    @Wire
	    private Button createRoom;
	    
	    private boolean flag = true;
	    
	    private Button[][] btn;
	    
	    @Wire
	    private Vbox gameScreen, otpScreen;
	    
	    EventQueue<Event> que;
	    
	    EventQueue<Event> sessions;
	    
	   ArrayList<String> otps = new ArrayList<>();
	    
	    ArrayList<String> userSes = new ArrayList<>();  
	    
	    @Override
	    public void doAfterCompose(Window comp) throws Exception {
	        // TODO Auto-generated method stub
	        super.doAfterCompose(comp);   
	      
	        que = EventQueues.lookup("tictactoe", EventQueues.APPLICATION, true);
	        
	        sessions = EventQueues.lookup("sessions", EventQueues.APPLICATION, true);
        	Sessions.getCurrent().setAttribute("room", "waitingRoom");

	        
	        btn = new Button[][] {{b00, b01, b02}, {b10, b11, b12}, {b20, b21, b22}};
	     
	        que.subscribe(new EventListener<Event>() {

	            public void onEvent(Event event) throws Exception {
	                // TODO Auto-generated method stub
	            	
	            	if (!Sessions.getCurrent().getAttribute("room").equals("room1")) {
	            		return;
	            	}
	                if(event.getName().equals("click")) {
	                    
	                    String data = (String)event.getData();
	                    String ses = data.split("@")[1];
	                    if(userSes.size()>=1 && userSes.get(userSes.size() -1).equals(ses)) {
	                        return;
	                    }
	                    int row = Character.getNumericValue(data.charAt(1));
	                    int col = Character.getNumericValue(data.charAt(2));
	                    Button b = btn[row][col];
	                    b.setLabel(flag ? "X" : "O");
	                    flag = !flag;
	                    if (checkWin()) {
	                        Messagebox.show("🎉 Player "+b.getLabel() + " wins!");
	                        reset();
	                    } else if (checkDraw()) {
	                        Messagebox.show("🤝 It's a draw!");
	                        reset();
	                    }
	                }
	                else if(event.getName().equals("reset")) {
	                    flag = true;
	                    for(int i = 0; i < 3; i++) {
	                        for(int j = 0; j < 3; j++) {
	                            Button b = btn[i][j];
	                            b.setLabel("");
	                        }
	                    }
	                }
	                else if(event.getName().equals("otp")) {
	                    String otp = (String)event.getData();
	                    if(otps.size() == 0) {
	                        otps.add(otp);
	                    }
	                    else if(otps.size() == 1 && otps.get(0).equals(otp)) {
	                        otps.add(otp);
	                    }
	                }
	            }
	        });
	        
	        sessions.subscribe(new EventListener<Event>() {
	            
	            @Override
	            public void onEvent(Event event) throws Exception {
	                // TODO Auto-generated method stub
	                String ses = (String)event.getData();
	                userSes.add(ses);
	            }
	        });
	    }
	    
	    @Listen("onClick = #createRoom")
	    public void createRoom() {
	        String otp = passcode.getText();
	        
	        if(otp.length() != 6) {
	            alert("Please Enter 6 Digit Passcode");
	            return;
	        }
	        
	        if(otps.size() == 0) {
	            gameScreen.setVisible(true);
	            otpScreen.setVisible(false);
		        Sessions.getCurrent().setAttribute("room", "room1");		      
	        }
	        
	        if(otps.size() == 2) {
	            alert("Room is already full");
	            return;
	        }
	        
	        que.publish(new Event("otp", null, otp));
	        
	        if(otps.size() == 1 && (otp.equals(otps.get(0)))) {
	            gameScreen.setVisible(true);
	            otpScreen.setVisible(false);
	        	Sessions.getCurrent().setAttribute("room", "room1");

	        }
	        else if(otps.size() == 1 && !(otp.equals(otps.get(0)))){
	            alert("Passcode is incorrect");
	        }
	        
	        
	    }

	    @Listen("onClick = #b00, #b01, #b02, #b10, #b11, #b12, #b20, #b21, #b22 ")
	    public void gamePlay(Event e) {
	        Button b = (Button) e.getTarget();
	        String ses = Sessions.getCurrent().getNativeSession().toString().substring(50);
	        if (!b.getLabel().isEmpty())
	            return;
	        que.publish(new Event("click", null, b.getId()+"@"+ses));
	        
	        sessions.publish(new Event("u-ses", null, ses));
	    }
	    
	    @Listen("onClick = #reset")
	    public void reset() {
	        que.publish(new Event("reset", null, null));
	    }

	    public boolean checkWin() {
	        if (b00.getLabel().equals(b01.getLabel().equals(b02.getLabel()) ? b01.getLabel() : "A") && b00.getLabel() != ""
	                || b10.getLabel().equals(b11.getLabel().equals(b12.getLabel()) ? b11.getLabel() : "A")
	                        && b10.getLabel() != ""
	                || b20.getLabel().equals(b21.getLabel().equals(b22.getLabel()) ? b21.getLabel() : "A")
	                        && b20.getLabel() != ""
	                || b00.getLabel().equals(b10.getLabel().equals(b20.getLabel()) ? b10.getLabel() : "A")
	                        && b00.getLabel() != ""
	                || b21.getLabel().equals(b01.getLabel().equals(b11.getLabel()) ? b01.getLabel() : "A")
	                        && b21.getLabel() != ""
	                || b02.getLabel().equals(b12.getLabel().equals(b22.getLabel()) ? b12.getLabel() : "A")
	                        && b02.getLabel() != ""
	                || b00.getLabel().equals(b11.getLabel().equals(b22.getLabel()) ? b11.getLabel() : "A")
	                        && b00.getLabel() != ""
	                || b20.getLabel().equals(b11.getLabel().equals(b02.getLabel()) ? b11.getLabel() : "A")
	                        && b20.getLabel() != "") {
	            return true;
	        }
	        return false;

	    }

	    public boolean checkDraw() {
	        for (Button b : new Button[] { b00, b01, b02, b10, b11, b12, b20, b21, b22 }) {
	            if (b.getLabel().isEmpty())
	                return false;
	        }
	        return true;
	    }

	}

