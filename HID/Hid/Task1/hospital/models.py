import email
from tkinter.constants import S

from django.db import models
from django.contrib.auth.models import User
# Create your models here.

class Doctor(models.Model):
    SPECIALTY_CHOICES = [
            ("Cardiology", "Cardiologist"),
            ("Dermatology", "Dermatologist"),
            ("Neurology", "Neurologist"),
        ]

    name = models.CharField(max_length=20)
    surname = models.CharField(max_length=20)
    speciality = models.CharField(max_length = 20, choices = SPECIALTY_CHOICES)
    image = models.ImageField(upload_to= "doctors/",blank = True,null = True)
    institution = models.CharField(max_length=150)
    completed_appointments = models.PositiveIntegerField(default=0)
    email = models.EmailField()
    phone = models.CharField(max_length=30)

    def __str__(self):
        return  f"Dr. {self.name} {self.surname} ({self.get_speciality_display()})"

class Patient(models.Model):
    GENDER_CHOICES = [
        ("M", "Male"),
        ("F", "Female"),
    ]
    name = models.CharField(max_length=20)
    surname = models.CharField(max_length=20)
    gender = models.CharField(max_length=1, choices=GENDER_CHOICES)
    email = models.EmailField()

    def __str__(self):
            return self.name
