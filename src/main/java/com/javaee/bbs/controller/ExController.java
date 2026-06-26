package com.javaee.bbs.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: tianzihe
 * @date: 2026/3/16 - 15:25
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Controller
@RequestMapping("/ex")
public class ExController {
    @RequestMapping("/hDello")
    @ResponseBody
    public String example(){

        return "Hello World.";
    }
    @RequestMapping(value = "/exget",method = RequestMethod.GET)
    @ResponseBody
    public String exGetWeb(@RequestParam(name = "current",defaultValue = "1")int current,
                           @RequestParam(name = "limit",defaultValue = "10")int limit){
        System.out.println(current);
        System.out.println(limit);
        return "This is an example,succeed.";
    }
    @RequestMapping(value = "/exget/{number}",method = RequestMethod.GET)
    @ResponseBody
public String exGetName(@PathVariable("number")int number){
    System.out.println(number);
        return "example,succeed";

    }
    @RequestMapping(value ="/customer",method = RequestMethod.POST)
    @ResponseBody
    public String saveCustomer(String name,String age){
        System.out.println(name);
        System.out.println(age);
        return "succeed.";
    }
    @RequestMapping(value = "/company",method=RequestMethod.GET)
    public ModelAndView getCompany(){
ModelAndView mav = new ModelAndView();
mav.addObject("name","腾寻");
        mav.addObject("software","qq");
        mav.setViewName("/demo/view");
        return mav;
    }
    @RequestMapping(value = "/school",method =RequestMethod.GET)
    public String getSchool(Model model){
        model.addAttribute("name","青岛滨海学院");
        model.addAttribute("softwore","论坛");
        return  "/demo/view";
    }
    @RequestMapping(value = "/student",method =RequestMethod.GET)
    @ResponseBody
    public Map<String, Object>getStudent(){
        Map<String,Object>student = new HashMap<>();
        student.put("name","张三");
        student.put("age","18");
        student.put("point","60.00");
        return student;
    }
}

