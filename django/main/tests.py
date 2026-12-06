from django.test import TestCase
from django.urls import reverse
from .models import Todo


class TodoViewTests(TestCase):
    def create_todo(self, **overrides):
        values = {
            'task': 'Buy groceries',
            'details': 'Milk and bread',
            'category': 'Personal',
            'status': 'Pending',
        }
        values.update(overrides)
        return Todo.objects.create(**values)

    def test_home_displays_todos(self):
        todo = self.create_todo()
        response = self.client.get(reverse('home'))
        self.assertEqual(response.status_code, 200)
        self.assertTemplateUsed(response, 'home.html')
        self.assertContains(response, todo.task)

    def test_about_page_renders(self):
        response = self.client.get(reverse('about'))
        self.assertEqual(response.status_code, 200)
        self.assertTemplateUsed(response, 'about.html')

    def test_create_page_renders_form(self):
        response = self.client.get(reverse('create'))
        self.assertEqual(response.status_code, 200)
        self.assertTemplateUsed(response, 'add.html')
        self.assertIn('form', response.context)

    def test_valid_create_saves_todo_and_redirects_home(self):
        response = self.client.post(reverse('create'), {
            'task': 'Write tests',
            'details': 'Cover the todo views',
            'category': 'Work',
            'status': 'Pending',
        })
        self.assertRedirects(response, reverse('home'))
        self.assertTrue(Todo.objects.filter(task='Write tests').exists())

    def test_invalid_create_does_not_save_todo(self):
        response = self.client.post(reverse('create'), {
            'task': '',
            'details': 'Missing task title',
            'category': 'Work',
            'status': 'Pending',
        })
        self.assertEqual(response.status_code, 200)
        self.assertTemplateUsed(response, 'add.html')
        self.assertEqual(Todo.objects.count(), 0)
        self.assertIn('task', response.context['form'].errors)

    def test_detail_page_displays_todo(self):
        todo = self.create_todo()
        response = self.client.get(reverse('details', args=[todo.pk]))
        self.assertEqual(response.status_code, 200)
        self.assertTemplateUsed(response, 'details.html')
        self.assertEqual(response.context['item'], todo)

    def test_update_page_displays_form(self):
        todo = self.create_todo()
        response = self.client.get(reverse('update', args=[todo.pk]))
        self.assertEqual(response.status_code, 200)
        self.assertTemplateUsed(response, 'update.html')
        self.assertEqual(response.context['form'].instance, todo)

    def test_valid_update_saves_changes_and_redirects_home(self):
        todo = self.create_todo()
        response = self.client.post(reverse('update', args=[todo.pk]), {
            'task': 'Buy fruit',
            'details': 'Apples and oranges',
            'category': 'Personal',
            'status': 'Done',
        })
        self.assertRedirects(response, reverse('home'))
        todo.refresh_from_db()
        self.assertEqual(todo.task, 'Buy fruit')
        self.assertEqual(todo.details, 'Apples and oranges')
        self.assertEqual(todo.status, 'Done')

    def test_delete_removes_todo_and_redirects_home(self):
        todo = self.create_todo()
        response = self.client.get(reverse('delete', args=[todo.pk]))
        self.assertRedirects(response, reverse('home'))
        self.assertFalse(Todo.objects.filter(pk=todo.pk).exists())
